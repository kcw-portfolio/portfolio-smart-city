package org.eclipse.dex.server.demo.services;


import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.HibModelProvider;
import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.ObjectRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.eclipse.dex.server.model.LwM2mModelProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ObjectDefinitionService {

	private static final Logger LOG = LoggerFactory.getLogger(ObjectDefinitionService.class);
	
	
	private ObjectRepository repository;
	
	private LwM2mModelProvider modelProvider;
	
	public ObjectDefinitionService() {
		repository = RepositoryInterceptor.generateRepository(ObjectRepository.class);			
	}
	
	public ObjectDefinitionService(LwM2mModelProvider modelProvider) {
		this.modelProvider = modelProvider;		
		this.repository = RepositoryInterceptor.generateRepository(ObjectRepository.class);	
	}
		
	public ObjectDefinition findOneByObjectID(int id) {
		return repository.findOneById(id);
	}
	
	public ResultDataTable findAll(SearchParam searchParam) {
		return repository.findAll(searchParam);
	}	
	
	public ObjectDefinition insert(ObjectDefinition object) {	
		ObjectDefinition inserted = null;
		
		if (object == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);				
		}
		
		if (object.getName() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Name"));					
		}
		
		object.setInserted(new Date());
		object.setUpdated(new Date());
		
		inserted = repository.insert(object);
		
		reQueryObjectModel();			    
	    return inserted;
	}
	
	public ObjectDefinition update(ObjectDefinition update) {			
		
		ObjectDefinition origin, result = null;		

		origin = findOneByObjectID(update.getId());
		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		update.setUpdated(new Date());
		
		MapStructMapper.INSTANCE.update(update, origin);
		result = repository.update(origin);				
		
		reQueryObjectModel();	    
		
	    return result;
	}
	
	public Map<Object, List<ObjectDefinition>> findMatchObjectDefinitions(String column, String[] parameters) {			
		return repository.findAllByColumnAndParameters(column, parameters);		 
	}	
	
	public void deleteObjects(List<Integer> ids) {	
		
		List<ObjectDefinition> finds = (List<ObjectDefinition>) repository.findAllByIdIn(ids).getData();
		
		if(ids.size() != finds.size()) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		repository.deleteByIdIn(ids);					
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
