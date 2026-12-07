package org.eclipse.dex.server.demo.services;


import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.HibModelProvider;
import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.ResourceRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.eclipse.dex.server.model.LwM2mModelProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResourceDefinitionService {

	private static final Logger LOG = LoggerFactory.getLogger(ResourceDefinitionService.class);
	
	private ResourceRepository repository;
	
	private LwM2mModelProvider modelProvider;
	
	private ObjectDefinitionService objectDefinitionService;
	
	public ResourceDefinitionService() {
		repository = RepositoryInterceptor.generateRepository(ResourceRepository.class);		
	}
	
	public ResourceDefinitionService(LwM2mModelProvider modelProvider) {
		this.modelProvider = modelProvider;		
		repository = RepositoryInterceptor.generateRepository(ResourceRepository.class);
	}
	
	public ResourceDefinitionService(LwM2mModelProvider modelProvider, ObjectDefinitionService objectDefinitionService) {
		this(modelProvider);
		this.objectDefinitionService = objectDefinitionService;	
	}
		
	public ResultDataTable findAll(SearchParam searchParam) {
		return repository.findAll(searchParam);		
	}		
	
	public ResultDataTable findAll(int objectId, SearchParam searchParam) {
		return repository.findAllByIdOfObject(objectId, searchParam);
		
	}
	
	public ResourceDefinition findOneByObjectIdAndResourceId(int objectId, int id) {
		
		if (objectId < 0 || id < 0) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_INVALID_PARAMETER);
		}
		
		return repository.findOneByIdOfObjectAndId(objectId, id);
	}	
	
	public ResourceDefinition insert(Integer objectId, ResourceDefinition resource) {		
		ResourceDefinition inserted = null;
		
		if (resource == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		if (resource.getName() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Name"));
		}			
		
		ObjectDefinition object = objectDefinitionService.findOneByObjectID(objectId);
		
		if(object == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST.setArgs("ObjectDefinition"));
		}			
		
		resource.setObject(object);
		
		resource.setInserted(new Date());
		resource.setUpdated(new Date());
		
		inserted = repository.insert(resource);		
		reQueryObjectModel();	    
		
	    return inserted;
	}
	
	public ResourceDefinition update(Integer objectId, ResourceDefinition update) {		
		
		ResourceDefinition updated = null;						
		ResourceDefinition exist = findOneByObjectIdAndResourceId(objectId, update.getId());
		
		if(exist == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		update.setUpdated(new Date());
			
		MapStructMapper.INSTANCE.update(update, exist);		
		
		updated = repository.update(exist);
		
		reQueryObjectModel();
		
	    return updated;
	}	
	
	public Map<Object, List<ResourceDefinition>> findMatchResourceDefinitions(String column, String[] parameters) {			
		return repository.findAllByColumnAndParameters(column, parameters);	
	}
	
	//Multi Delete Resource
	public void deleteResources(int objectId, List<Integer> ids) {	    
		repository.deleteByIdOfObjectAndIdIn(objectId, ids);
		reQueryObjectModel();		 
	}
	
	//등록/수정/삭제 후 lwm2m server의 model 정보업데이트 처리
	public void reQueryObjectModel() {
		if(modelProvider != null && modelProvider instanceof HibModelProvider) {
			try {
				((HibModelProvider) modelProvider).refresh();
			} catch (Exception e) {
				LOG.error("ModelProvider refresh fail. : {}", e.getMessage());			
			} 
		}else {
			LOG.debug("Refresh modelProvider failed. check modelProvider.");
		}
	}

}
