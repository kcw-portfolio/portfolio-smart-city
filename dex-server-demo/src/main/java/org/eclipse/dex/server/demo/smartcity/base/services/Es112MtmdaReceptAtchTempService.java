package org.eclipse.dex.server.demo.smartcity.base.services;

import static java.util.Objects.nonNull;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.Response;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.eclipse.dex.core.util.Base64;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtchTemp;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Es112MtmdaReceptAtchTempRepository;
import org.eclipse.dex.server.demo.utils.FileUtil;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.NetWorkUtils;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Es112MtmdaReceptAtchTempService {

	private static final Logger LOG = LoggerFactory.getLogger(Es112MtmdaReceptAtchTempService.class);

	private Es112MtmdaReceptAtchTempRepository repository;

	public Es112MtmdaReceptAtchTempService() {
		repository = RepositoryInterceptor.generateRepository(Es112MtmdaReceptAtchTempRepository.class);
	}

	//	    public List<Es112MtmdaReceptAtchTemp> insert(final FormDataMultiPart[] formDataMultiParts) {
	public List<Es112MtmdaReceptAtchTemp> insert(FormDataMultiPart formDataMultiParts, HttpServletRequest req) {

		int fileUploadMaxSizeMb = 1000;

		List<Es112MtmdaReceptAtchTemp> list = new ArrayList<>();

		String temporaryDirectory = AppConfig.getProperties().getProperty("tempSmartCityDirectory");

		Path fileStorageLocation1 = Paths.get(temporaryDirectory.trim() + "/").toAbsolutePath().normalize();

		try {

			LOG.debug("temporaryDirectory : " + temporaryDirectory);
			int cnt = 0;

			//	            for (FormDataMultiPart multipartFile : formDataMultiParts) {
			//	                LOG.debug("cnt : " + ++cnt);
			try {
				Response response = null;
				Es112MtmdaReceptAtchTemp fileTemporary = new Es112MtmdaReceptAtchTemp();

				Map<String, List<FormDataBodyPart>> fields = formDataMultiParts.getFields();
				//	                    Map<String, List<FormDataBodyPart>> fields = formDataMultiParts.getFields();

				for (Map.Entry<String, List<FormDataBodyPart>> entry : fields.entrySet()) {
					List<FormDataBodyPart> formDataBodyParts = fields.get(entry.getKey());

					for (FormDataBodyPart formDataBodyPart : formDataBodyParts) {

//						String mimeType = formDataMultiParts.getMediaType().toString();
						String mimeType = formDataBodyPart.getMediaType().toString();

						byte[] fileAsBytes = formDataBodyParts.get(0).getValueAs(byte[].class);

						if (FileUtil.bytesToMeg(fileAsBytes.length) > fileUploadMaxSizeMb && fileUploadMaxSizeMb > 0) {
							throw new BadRequestException("Uploaded file size is bigger than :" + fileUploadMaxSizeMb);
						}

						String originFileName = new String(formDataBodyPart.getContentDisposition().getFileName().getBytes("iso-8859-1"), "UTF-8");
						if (originFileName.contains("\\")) {
							originFileName = FileUtil.getFileNameFromFileFullPath(originFileName);
						}

						LOG.debug("multipartfile originFileName : " + originFileName); // 파일 이름

						//	      	                    Date date = new Date();
						//	      	                    SimpleDateFormat format = new SimpleDateFormat("yyyy");
						//	      	                    String year = format.format(date);
						String path = temporaryDirectory /* + "/" + year */;
						LOG.debug("path : " + path);
						File f = new File(path);
						if (!f.exists()) {
							f.mkdirs();
						}

						Path fileStorageLocation2 = Paths.get(path.trim() + "/").toAbsolutePath().normalize();

						UUID uuid = UUID.randomUUID();
						Long unixTime = System.currentTimeMillis();
						String ext = FilenameUtils.getExtension(originFileName);
						Character type = null;
						if (nonNull(mimeType)) {
							if (mimeType.contains("image"))
								type = '0';
							if (mimeType.contains("video"))
								type = '1';
						}

						String uploadFileName = unixTime.toString() + "_" + uuid.toString() + "." + ext;
						cnt++;
						fileTemporary.setSeqNo(cnt);
						fileTemporary.setImgUrl(uploadFileName);
						fileTemporary.setImgTyCd(type);
						fileTemporary.setSetKey(uuid.toString());
						fileTemporary.setInsertedId(LoginInfo.getLoginInfo(req).getUserSeq());
						fileTemporary.setInsertedIp(NetWorkUtils.getClientIp(req));
						fileTemporary.setInserted(new Date());

						list.add(fileTemporary);
						repository.insert(fileTemporary);
						fileTemporary = getFileTemporaryOne(fileTemporary.getSetKey());
						response = Response.ok().entity(fileTemporary).build();

						// 파일 복사 처리
						if (response.getStatus() == Response.Status.OK.getStatusCode() || response.getStatus() == Response.Status.CREATED.getStatusCode()) {
							//	    									InputStream is = formDataBodyPart.getValueAs(InputStream.class);
							//	    	                        InputStream is = multipartFile.getInputStream();
							InputStream is = formDataBodyPart.getValueAs(InputStream.class);
							Es112MtmdaReceptAtchTemp rtnFileTemporary = (Es112MtmdaReceptAtchTemp) response.getEntity();

							try {
								// Path targetLocation1 = fileStorageLocation1.resolve(saveName); // 임시파일 폴더 파일
								Path targetLocation2 = fileStorageLocation2.resolve(uploadFileName); // 실제파일

								LOG.debug("targetLocation2 : " + targetLocation2.toString());
								// Files.copy(is, targetLocation1, StandardCopyOption.REPLACE_EXISTING);
								// Files.copy(targetLocation1, targetLocation2, StandardCopyOption.REPLACE_EXISTING);
								Files.copy(is, targetLocation2, StandardCopyOption.REPLACE_EXISTING);
								LOG.debug("file copy success.................");
							} catch (IOException e) {
								e.printStackTrace();
							}
							LOG.info("rtnFileTemporary : " + rtnFileTemporary.getAtchTempId());
						} else {
							LOG.error("code : " + response.getStatus() + ", message : " + response.getEntity());
						}
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			//	            }

		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}

	public Es112MtmdaReceptAtchTemp insert(String originImageDataBytes, HttpServletRequest req) {

		int fileUploadMaxSizeMb = 1000;

		String temporaryDirectory = AppConfig.getProperties().getProperty("tempSmartCityDirectory");

		Es112MtmdaReceptAtchTemp fileTemporary = new Es112MtmdaReceptAtchTemp();

		try {

			LOG.debug("temporaryDirectory : " + temporaryDirectory);
			int cnt = 0;

			try {
				Response response = null;

				String mimeType = originImageDataBytes.substring(0, originImageDataBytes.indexOf(",")).trim();

				UUID uuid = UUID.randomUUID();
				Long unixTime = System.currentTimeMillis();
				String regex = "\\/(.*?);";

				Pattern pattern = Pattern.compile(regex);
				Matcher matcher = pattern.matcher(mimeType);

				String ext = null;

				if (matcher.find()) {
					ext = matcher.group().trim();
					ext = ext.substring(1, ext.length() - 1);
					LOG.info("ext : " + ext);
				}
				Character type = null;
				if (nonNull(mimeType)) {
					if (mimeType.contains("image"))
						type = '0';
					if (mimeType.contains("video"))
						type = '1';
				}

				String uploadFileName = unixTime.toString() + "_" + uuid.toString() + "." + ext;
				
				String imageDataBytes = originImageDataBytes.substring(originImageDataBytes.indexOf(",") + 1).trim();
				
				byte[] data = Base64.decodeBase64(imageDataBytes);
				InputStream stream = new ByteArrayInputStream(data);

				byte[] fileAsBytes = IOUtils.toByteArray(stream);

				if (FileUtil.bytesToMeg(fileAsBytes.length) > fileUploadMaxSizeMb && fileUploadMaxSizeMb > 0) {
					throw new BadRequestException("Uploaded file size is bigger than :" + fileUploadMaxSizeMb);
				}

				String path = temporaryDirectory /* + "/" + year */;
				LOG.debug("path : " + path);
				File f = new File(path);
				if (!f.exists()) {
					f.mkdirs();
				}

				Path fileStorageLocation2 = Paths.get(path.trim() + "/").toAbsolutePath().normalize();

				cnt++;
				fileTemporary.setSeqNo(cnt);
				fileTemporary.setImgUrl(uploadFileName);
				fileTemporary.setImgTyCd(type);
				fileTemporary.setSetKey(uuid.toString());
				fileTemporary.setInsertedId(LoginInfo.getLoginInfo(req).getUserSeq());
				fileTemporary.setInsertedIp(NetWorkUtils.getClientIp(req));
				fileTemporary.setInserted(new Date());

				repository.insert(fileTemporary);
				fileTemporary = getFileTemporaryOne(fileTemporary.getSetKey());
				response = Response.ok().entity(fileTemporary).build();

				// 파일 복사 처리
				if (response.getStatus() == Response.Status.OK.getStatusCode() || response.getStatus() == Response.Status.CREATED.getStatusCode()) {
					Es112MtmdaReceptAtchTemp rtnFileTemporary = (Es112MtmdaReceptAtchTemp) response.getEntity();

					try {
						Path targetLocation2 = fileStorageLocation2.resolve(uploadFileName); // 실제파일

						LOG.debug("targetLocation2 : " + targetLocation2.toString());
						Files.write(targetLocation2, data, StandardOpenOption.CREATE);
//						.copy(stream, targetLocation2, StandardCopyOption.REPLACE_EXISTING);
						LOG.debug("file copy success.................");
					} catch (IOException e) {
						e.printStackTrace();
					}
					LOG.info("rtnFileTemporary : " + rtnFileTemporary.getAtchTempId());
				} else {
					LOG.error("code : " + response.getStatus() + ", message : " + response.getEntity());
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return fileTemporary;
	}

	public Es112MtmdaReceptAtchTemp getFileTemporaryOne(/* long seq, */String key) {
		Es112MtmdaReceptAtchTemp fileTemporary = null;
		try {
			fileTemporary = repository.getOneBySetKey(/* seq, */ key);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		return fileTemporary;
	}

}
