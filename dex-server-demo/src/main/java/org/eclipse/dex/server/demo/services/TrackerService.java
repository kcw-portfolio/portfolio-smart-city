package org.eclipse.dex.server.demo.services;

import java.util.Date;
import java.util.List;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.Tracker;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.TrackerRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TrackerService {

	private static final Logger LOG = LoggerFactory.getLogger(TrackerService.class);
	
	private TrackerRepository repository;
	
	public TrackerService() {
		repository = RepositoryInterceptor.generateRepository(TrackerRepository.class);
	}
		
	public Tracker findOneByTrackerID(Long id) {
		if(id == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		return repository.findOneById(id);
	}
	
	public ResultDataTable findTrackerList(SearchParam searchParam) {
		return repository.findAll(searchParam);
	}	
	
	public Tracker insert(Tracker tracker) {	  
		if(tracker == null){	        
    		throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
    	}	
    	
    	if(tracker.getName() == null) {
    		throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Name"));
    	}
    	
	    return repository.insert(tracker);
	}
	
	public Tracker update(Tracker update) {	
		Tracker checkTracker = null;
		
		if(update == null){	        
    		throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
    	}
		
		if(update.getId() == null){	        
    		throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Id"));
    	}
		
		if(update.getName() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Name"));
		}
		
		checkTracker = findOneByTrackerID(update.getId());
		
		if(checkTracker == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}		
		
		update.setUpdated(new Date());			
	    return repository.update(update);
	}		
	
	public void deleteTrackers(List<Long> idList) {	    		
		repository.deleteByIdIn(idList);		
	}
}
