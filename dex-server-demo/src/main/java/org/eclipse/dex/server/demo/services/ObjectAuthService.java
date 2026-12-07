package org.eclipse.dex.server.demo.services;


import java.util.Date;
import java.util.List;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.ObjectPermission;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.ObjectAuthRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ObjectAuthService {

	private static final Logger LOG = LoggerFactory.getLogger(ObjectAuthService.class);
			
	private ObjectAuthRepository repository;
	
	public ObjectAuthService(){
		repository = RepositoryInterceptor.generateRepository(ObjectAuthRepository.class);			
	}
		
	public ObjectPermission findOneByObjectAuthID(Integer id) {
		
		if (id == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_INVALID_PARAMETER.setArgs("Id"));
		}
		
		return repository.findOneById(id);
	}
	
	public ResultDataTable findAll(SearchParam param) {
		return repository.findAll(param);
	}	
	
	public ObjectPermission insert(ObjectPermission objectAuth) {	 
		
		if (objectAuth == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
	    return repository.insert(objectAuth);
	}
	
	public ObjectPermission insertOrUpdate(int objectAuthId, ObjectPermission objectAuth) {		
		
		if (objectAuth == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}	
		
		objectAuth.setId(objectAuthId);	
		
	    try {
			return repository.insertOrUpdate(objectAuth);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}
	}
	
	public List<ObjectPermission> insertOrUpdateMulti(List<ObjectPermission> objectAuthList) {					
	    try {
			return repository.insertOrUpdateMulti(objectAuthList);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);		
		}		
	}
	
	public ObjectPermission update(ObjectPermission update) {	  
				
		ObjectPermission origin = repository.findOneById(update.getId());		
		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		update.setUpdated(new Date());
		
		MapStructMapper.INSTANCE.update(update, origin);
		
	    return repository.update(update);
	}
	
	//all clear
	public void deleteDefineAuthAll() {	   
		repository.deleteDefineAuthAll();
	}	
	
	//Multi Delete Object
	public void deleteObjectAuths(List<Integer> ids) {	
		repository.deleteByIdIn(ids);		
	}

	public ResultDataTable findAllbyIdIn(List<Integer> ids) {		
		return repository.findAllByIdIn(ids);
	}		
		
}
