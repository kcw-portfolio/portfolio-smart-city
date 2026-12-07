package org.eclipse.dex.server.demo.smartcity.base.services;

import java.util.Date;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.Camera;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.repositories.CameraRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class CameraService {

	private static final Logger LOG = LoggerFactory.getLogger(CameraService.class);

	private CameraRepository cameraRepository;

	public CameraService() {
		this.cameraRepository = RepositoryInterceptor.generateRepository(CameraRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return cameraRepository.findAll(searchParam);
	}

	public Camera findOneBySeq(Long seq) {
		return cameraRepository.findOneByseq(seq);
	}

	public Camera insertOne(Camera camera) {

		if (camera == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		return cameraRepository.insert(camera);
	}

	public Camera updateOne(Long seq, Camera camera) {
		Camera rtnOne = null;
		ObjectMapper mapper = new ObjectMapper();
		Camera oriOne = null;
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

		try {
			oriOne = findOneBySeq(seq);
			Camera finalMapper = null;
			camera.setUpdated(new Date());
			String updateJsonString = null;
			updateJsonString = mapper.writeValueAsString(camera);
			//null 아닌 데이터 원시데이터에서 가져와 셋팅
			finalMapper = mapper.readerForUpdating(oriOne).readValue(updateJsonString);

			cameraRepository.update(finalMapper);
			rtnOne = findOneBySeq(seq);

		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return rtnOne;
	}

	public void delete(String[] seqList) {

		try {

			for (String seq : seqList) {
				cameraRepository.deleteBySeq(Long.parseLong(seq));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public Boolean existId(String id) {
		Boolean result = true;
			
		Camera camera = cameraRepository.getOneByDeviceId(id);
		if(camera != null) {
			result = false;
		}
		
		return result;
			
	}

}
