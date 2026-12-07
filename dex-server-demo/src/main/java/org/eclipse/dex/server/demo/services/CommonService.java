package org.eclipse.dex.server.demo.services;

import java.util.Date;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.Setting;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.CommonRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CommonService {

	private static final Logger LOG = LoggerFactory.getLogger(CommonService.class);
	
	private CommonRepository repository;

	public CommonService() {	
		repository = RepositoryInterceptor.generateRepository(CommonRepository.class);			
	}
	
	public CommonService(CommonRepository repository) {
		this.repository = repository;
	}

	public ResultDataTable findAll() {
		return repository.findAll(null);
	}
	
	public ResultDataTable findAllByClassification(String classification) {
		return repository.findAllByClassification(classification);
	}
	
	public Setting findOneByClassificationAndKey(String classification,String key) {
		return repository.findOneByClassificationAndKey(classification,key);
	}
	
	public Setting findOneBySeq(long seq) {
		return repository.findOneBySeq(seq);
	}
	
	public Setting insert(Setting setting) {		
		
		if(setting== null){	        
	        throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
	    }	    
		
	    if(setting.getClassification() == null) {
	    	throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("classification"));		        
	    }	    
	    
	    if(setting.getSetKey() == null) {
	    	throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("key"));				       
	    }
	    
	    return repository.insert(setting);
	}
	
	public Setting update(Setting updateSrc) {	    		
		Setting originDst;
		
		if(updateSrc == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		originDst = findOneBySeq(updateSrc.getSeq());		
		
		if(originDst == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		updateSrc.setUpdated(new Date());
		    
		MapStructMapper.INSTANCE.update(updateSrc, originDst);		
			    
	    return repository.update(originDst);
	}
	
	public void deleteBySeq(long seq) {		
		
		Setting checkSetting = findOneBySeq(seq);	
		
		if(checkSetting == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}			
		
		repository.deleteBySeq(seq);  
	}
	
	public void deleteByClassification(String classification) {	 
		
		classification = classification.toUpperCase();
		ResultDataTable result = findAllByClassification(classification);	  
		
		if(result.getData().size() <= 0) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}	
		
		repository.deleteByClassification(classification);	   
	}
	
	public void deleteByClassificationAndKey(String classification, String key) {	
		
		classification = classification.toUpperCase();
		Setting checkSetting = findOneByClassificationAndKey(classification,key);	    
	
		if(checkSetting == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}		
		
		repository.deleteByClassificationAndKey(classification, key);	   
	}
	
}
