package org.eclipse.dex.server.demo.services;

import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.HierarchyGroupRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.modeshape.common.text.Inflector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HierarchyGroupService {
	
	private static final Logger LOG = LoggerFactory.getLogger(HierarchyGroupService.class);	
	
	private static HierarchyGroupRepository repository;
	
	public final Inflector inflector  = new Inflector();
	
	public HierarchyGroupService(){		
		repository = RepositoryInterceptor.generateRepository(HierarchyGroupRepository.class);						
	}
	
    public HierarchyGroupService(HierarchyGroupRepository repository) {
    	HierarchyGroupService.repository = repository; 
	}

	public ResultDataTable findAll(SearchParam searchParam) {                
        return repository.findAll(searchParam);        
    }    
	
	public static HierarchyGroup findOneById(String id) {	
		HierarchyGroup find = repository.findOneById(id, null);				
		return find;
	}
	
	public static HierarchyGroup findOneBySeq(long seq) {	
		HierarchyGroup find = repository.findOneBySeq(seq, null);		
		return find;
	}
	
	public HierarchyGroup insert(HierarchyGroup insertGroup) {
		
		HierarchyGroup inserted;			
		Date now = new Date();
		
		if(insertGroup == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		if(insertGroup.getId() == null) {					
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Id"));
		}
		
		if(HierarchyGroupService.findOneById(insertGroup.getId()) != null){					
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Id"));				
		}
		
		HierarchyItem unclassified = new HierarchyItem(insertGroup, "Unallocated", 0l, 01, 01, now, now); 
		HierarchyItem defaultItem = new HierarchyItem(insertGroup, "Default", 0l, 1l, 01, now, now); 
		HierarchyItem totalItem = new HierarchyItem(insertGroup, "Total", 0l, -1l, 01, now, now); 		
		
		if(insertGroup.getMaxDepth() == null) {
			insertGroup.setMaxDepth(0l);
		}
		
		if(insertGroup.getSlug() == null) {
			insertGroup.setSlug(insertGroup.getId());
		}	
		
		insertGroup.setInserted(now);
		insertGroup.setUpdated(now);		
		
		insertGroup.setUnclassified(unclassified);
		
		insertGroup.getAllItems().add(unclassified);
		insertGroup.getAllItems().add(defaultItem);
		insertGroup.getAllItems().add(totalItem);
		
		inserted = repository.insert(insertGroup);							
		
		return inserted;		
	}
	
	public HierarchyGroup update(HierarchyGroup updateCategoryGroup) {
		
		if(updateCategoryGroup == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		if(updateCategoryGroup.getSeq() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Seq"));
		}
		
		HierarchyGroup origin = findOneBySeq(updateCategoryGroup.getSeq());
		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		if(updateCategoryGroup.getId() != null && !origin.getId().equals(updateCategoryGroup.getId())) {
			if(findOneById(updateCategoryGroup.getId()) != null) {
				throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Id"));
			}
		}	
		
		if(updateCategoryGroup.getMaxDepth() == null) {
			updateCategoryGroup.setMaxDepth(0l);
		}
		
		MapStructMapper.INSTANCE.update(updateCategoryGroup, origin);
		
		return repository.update(origin);		
	}
	
	public void delete(long seq) {	
		
		HierarchyGroup exist = repository.findOneBySeq(seq, null);
        
		if(exist == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		if("domains".equals(exist.getId())) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_IMPOSSIBLE);
		}
		
		repository.delete(new HierarchyGroup(seq));				
	}
	
	public boolean isAvailableDepth(String id, long depth, Session re_use) {
		HierarchyGroup find = repository.findOneById(id, re_use);	
		
		if(find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST.setArgs("HierarchyGroup"));
		}
		
		return (find.getMaxDepth() == 0 ? true : (find.getMaxDepth() >= depth));
	}

	public Map<Object, List<HierarchyGroup>> findMatched(String column, String[] parameters) {			
		return repository.findAllByColumnAndParameters(column, parameters);						
	}		

}
