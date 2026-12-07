package org.eclipse.dex.server.demo.services;


import java.util.Date;
import java.util.List;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.ResourcePermission;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.ResourceAuthRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResourceAuthService {

	private static final Logger LOG = LoggerFactory.getLogger(ResourceAuthService.class);
	
	private ResourceAuthRepository repository;		
	
	public ResourceAuthService() {
		repository = RepositoryInterceptor.generateRepository(ResourceAuthRepository.class);		
	}
	
	public ResultDataTable findResoucesByObjectAuthID(int objectAuthId) {
		return repository.findAllByObjectAuthId(objectAuthId);		
	}
	
	public ResourcePermission findOneByfindOneByObjectAuthIDNResourceAuthID(int objectAuthId, int id) {
		return repository.findOneByObjectAuthIdAndId(objectAuthId, id);
	}	
	
	public ResourcePermission insert(int objectAuthId, ResourcePermission resourceAuth) {		
		
		if (resourceAuth == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		resourceAuth.setObjectAuthId(objectAuthId);
		
	    return repository.insert(resourceAuth);
	}
	public ResourcePermission insertOrUpdate(int objectAuthId, int resourceAuthId, ResourcePermission resourceAuth) {	
		
		if (resourceAuth == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}				

		resourceAuth.setId(resourceAuthId);	
		resourceAuth.setObjectAuthId(objectAuthId);
		
	    try {
			return repository.insertOrUpdate(resourceAuth);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}
	}
	
	public List<ResourcePermission> insertOrUpdateMulti(Integer objectAuthId, List<ResourcePermission> resourceAuthList) {		    
	    try {
			return repository.insertOrUpdateMulti(objectAuthId, resourceAuthList);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}
	}	
	
	public ResourcePermission update(int objectAuthId, ResourcePermission update) {	  		
		
		ResourcePermission origin = findOneByfindOneByObjectAuthIDNResourceAuthID(objectAuthId, update.getId());
		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		update.setUpdated(new Date());		
		MapStructMapper.INSTANCE.update(update, origin);
			
	    return repository.update(origin);
	}	
	
	public void deleteByObjectAuthId(int objectAuthId) {	    
		repository.deleteByObjectAuthId(objectAuthId);
	}
	
	public void deleteResourcetAuth(int objectAuthId, int resourceAuthId) {	    
		repository.deleteByObjectAuthIdAndId(objectAuthId, resourceAuthId);
	}

	public ResultDataTable findAll(int objectId, List<Integer> ids) {
		return repository.findAllByObjectAuthIdAndIdIn(objectId, ids);
	}
}
