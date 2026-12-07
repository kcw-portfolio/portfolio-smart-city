package org.eclipse.dex.server.demo.services;

import java.util.Arrays;
import java.util.Date;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.ObservationInfo;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.ObservationInfoRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ObservationInfoService {
private static final Logger LOG = LoggerFactory.getLogger(ObservationInfoService.class);
	
	private ObservationInfoRepository repository;
	
	public ObservationInfoService() {
		repository = RepositoryInterceptor.generateRepository(ObservationInfoRepository.class);			
	}
	
	public ObservationInfo findOneByObservationInfoID(long observationInfoId) {
		return repository.findOneBySeq(observationInfoId);
	}
	
	public ObservationInfo findOneByEndpointAndPath(String endpoint, String path) {
		return repository.findOneByEndpointAndPath(endpoint, path);
	}
	
	public ResultDataTable findAllByEndpoint(String endpoint, SearchParam searchParam) {
		return repository.findAllByEndpoint(endpoint, searchParam);
	}
	
	public ResultDataTable findAll(SearchParam searchParam) {
		return repository.findAll(searchParam);
	}
	
	public ObservationInfo insert(ObservationInfo observationInfo) {		    	
	    return repository.insert(observationInfo);
	}	
	
	public ObservationInfo insert(String endpoint, String path) {	   
		ObservationInfo newObservationInfo = null;
		
		if(endpoint == null || "".equalsIgnoreCase(endpoint) || path == null || "".equalsIgnoreCase(path)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		} 
		
		ObservationInfo origin = findOneByEndpointAndPath(endpoint,path);	
		
		if(origin != null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);				
		}
		
		newObservationInfo =new ObservationInfo(endpoint, path);		   
		newObservationInfo.setInserted(new Date());
	    	
	    return insert(newObservationInfo);	
	}
	
	//One delete
	public void deleteByObservationInfoId(long observationInfoId) {			
		repository.deleteBySeq(observationInfoId);	   
	}
	
	//Delete All
	public void deleteByEndpoint(String endpoint) {	   
		repository.deleteByEndpoint(endpoint);	
	}
	
	//Multi Delete ObservationInfo
	public void deleteObservationInfos(Long[] observationInfoIdList) {	   
		repository.deleteBySeqIn(Arrays.asList(observationInfoIdList));
	}
		
}
