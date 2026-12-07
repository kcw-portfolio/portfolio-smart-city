package org.eclipse.dex.server.demo.smartcity.base.services;

import static java.util.Objects.nonNull;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaRecept;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtch;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtchTemp;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Es112MtmdaReceptAtchRepository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Es112MtmdaReceptAtchTempRepository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Es112MtmdaReceptRepository;
import org.eclipse.dex.server.demo.smartcity.module.sftp.service.FileSystemService;
import org.eclipse.dex.server.demo.smartcity.module.sftp.service.impl.FileSystemServiceImpl;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.NetWorkUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Es112MtmdaReceptAtchService {

	private static final Logger LOG = LoggerFactory.getLogger(Es112MtmdaReceptService.class);

	private Es112MtmdaReceptAtchRepository es112MtmdaReceptAtchRepository;
	private Es112MtmdaReceptRepository es112MtmdaReceptRepository;
	private Es112MtmdaReceptAtchTempRepository es112MtmdaReceptAtchTempRepository;

	private FileSystemService fileSystemService = new FileSystemServiceImpl();

	public Es112MtmdaReceptAtchService() {
		this.es112MtmdaReceptAtchRepository = RepositoryInterceptor.generateRepository(Es112MtmdaReceptAtchRepository.class);
		this.es112MtmdaReceptAtchTempRepository = RepositoryInterceptor.generateRepository(Es112MtmdaReceptAtchTempRepository.class);
		this.es112MtmdaReceptRepository = RepositoryInterceptor.generateRepository(Es112MtmdaReceptRepository.class);
	}

	public Es112MtmdaReceptAtch findByImgUrl(String fileNm) {
		return es112MtmdaReceptAtchRepository.findByImgUrl(fileNm);
	}

	public void update(Es112MtmdaReceptAtch es112MtmdaReceptAtch) {
		es112MtmdaReceptAtchRepository.update(es112MtmdaReceptAtch);
	}

	public List<Response> transfer(Long seq, HashMap<String, String> map, HttpServletRequest req) {

		List<Response> file = new ArrayList<>();
		Response response = null;
		String key = null;
		// seq 없을 경우 강제 밀어넣기 수정

		for (int i = 0; i < map.size(); i++) {
			LOG.info("file" + (i + 1) + ":" + map.get("file" + (i + 1)));
			key = String.valueOf(map.get("file" + (i + 1)));
			LOG.info("key : " + key);
			response = getTempFileOne(key);

			if (nonNull(response.getEntity())) {

				Es112MtmdaReceptAtchTemp es112MtmdaReceptAtchTemp = (Es112MtmdaReceptAtchTemp) response.getEntity();
				try {
					String path = AppConfig.getProperties().getProperty("tempSmartCityDirectory").trim() + "/" + es112MtmdaReceptAtchTemp.getImgUrl();
					File content = new File(path);
					fileSystemService.uploadFile("./" + es112MtmdaReceptAtchTemp.getImgUrl().trim(), content);
					response = getTransFileOne(seq, key, req);
					file.add(response);
					// 상태값 03 변경
					Es112MtmdaRecept e = new Es112MtmdaRecept();
					Es112MtmdaReceptService eService = new Es112MtmdaReceptService();
					e.setMtmdaPrcsState("03");
					eService.updateOne(seq, e);
				} catch (Exception e) {
					response = Response.serverError().entity("sftp exception : " + e.getMessage()).build();
					file.add(response);
				}
			} else {
				response = Response.serverError().entity("entity null exception").build();
				file.add(response);
			}
		}

		return file;
	}

	public Response getTempFileOne(String key) {
		Es112MtmdaReceptAtchTemp tempFile;
		Response result;
		try {
			tempFile = es112MtmdaReceptAtchTempRepository.getOneBySetKey(key);
			result = Response.ok().entity(tempFile).build();

		} catch (Exception e) {
			e.printStackTrace();
			result = Response.serverError().build();
		}
		return result;
	}

	public Response getTransFileOne(Long seq, String key, HttpServletRequest req) {
		Es112MtmdaReceptAtch file = new Es112MtmdaReceptAtch();
		Es112MtmdaRecept es112MtmdaRecept = null;
		Es112MtmdaReceptAtchTemp fileTemporary = null;
		Response result = null;
		Date date = new Date();

		try {
			fileTemporary = es112MtmdaReceptAtchTempRepository.getOneBySetKey(key);

			file.setInserted(new Date());
			file.setInsertedId(LoginInfo.getLoginInfo(req).getUserSeq());
			file.setInsertedIp(NetWorkUtils.getClientIp(req));

			file.setEvtOcrNo(fileTemporary.getEvtOcrNo());
			file.setSeqNo(fileTemporary.getSeqNo());
			file.setImgUrl(fileTemporary.getImgUrl());
			file.setImgTyCd(fileTemporary.getImgTyCd());

			// seq가 null이어도 밀어넣기 수정
			es112MtmdaRecept = seq == null ? null : es112MtmdaReceptRepository.getOneByReceptId(seq);

			//순환 참조 수정
			if (es112MtmdaRecept != null) {
				es112MtmdaRecept.setImageSet(null);
			}

			file.setEs112MtmdaRecept(es112MtmdaRecept);
			/*
			 * if (loginData != null) { file.setInsertedBy(loginData.getSeq()); }
			 */
			file = es112MtmdaReceptAtchRepository.insert(file);
			//	            es112MtmdaReceptAtchRepository.refresh(file);

			result = Response.ok().entity(file).build();

		} catch (Exception e) {
			e.printStackTrace();
			result = Response.serverError().build();
		}

		// 파일 복사 처리
		if (result.getStatus() == Response.Status.OK.getStatusCode() || result.getStatus() == Response.Status.CREATED.getStatusCode()) {
			try {
				fileCopy((Es112MtmdaReceptAtch) result.getEntity()/* , year */);
			} catch (Exception e) {
				e.printStackTrace();
				result = Response.serverError().build();
			}
		} else {
			result = Response.serverError().build();
		}
		return result;
	}

	private void fileCopy(Es112MtmdaReceptAtch rtnFileTemporary/* , String year */) throws Exception {

		String sourcePath = AppConfig.getProperties().getProperty("tempSmartCityDirectory")/* + "/" + year */;
		String path = AppConfig.getProperties().getProperty("uploadSmartCityDirectory")/* + "/" + year */;

		Path fileStorageLocation1 = Paths.get(path.trim() + "/").toAbsolutePath().normalize();
		Path fileSourceLocation1 = Paths.get(sourcePath.trim() + "/").toAbsolutePath().normalize();
		String saveName = rtnFileTemporary.getImgUrl();

		File f = new File(path);
		if (!f.exists()) {
			f.mkdirs();
		}
		Path sourceLocation1 = fileSourceLocation1.resolve(rtnFileTemporary.getImgUrl());
		Path targetLocation1 = fileStorageLocation1.resolve(saveName);
		Files.copy(sourceLocation1, targetLocation1, StandardCopyOption.REPLACE_EXISTING);
		LOG.info("file copy success.................");
	}

	public String getCurSeq() {
		// TODO Auto-generated method stub
		return es112MtmdaReceptRepository.findNextVal();
	}

}
