package org.eclipse.dex.server.demo.services;

import static java.util.Objects.isNull;

import java.util.Date;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyTitle;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.HierarchyTitleRepository;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HierarchyTitleService {
	
	private static final Logger LOG = LoggerFactory.getLogger(HierarchyTitleService.class);
	
	private static HierarchyTitleRepository repository;
	
	private static HierarchyGroupService groupService = new HierarchyGroupService();
	
	public HierarchyTitleService() {
		repository = RepositoryInterceptor.generateRepository(HierarchyTitleRepository.class);		
	}
	
	public HierarchyTitle findOneByGroupIdAndSeq(String id, Long seq) {			
		return repository.findOneByIdOfGroupAndSeq(id, seq);	
	}
	
	public static HierarchyTitle findOneBySeq(long seq) {		
		return repository.findOneBySeq(seq, null);		
	}
	
	public ResultDataTable findAllByCategoryGroupId(String id, SearchParam searchParam) {		
		return repository.findAllByIdOfGroup(id, searchParam);		
	}
	
	public String findAll(SearchParam searchParam) throws Exception {
		String filter = null;
		String filterJsonString;
		
		ResultDataTable result;
		
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {			
			filter = searchParam.getFilter();
		}
		
		result = repository.findAll(searchParam);		
	
		filterJsonString = JsonUtil.getFilterJsonString(result, (filter==null ? HierarchyTitle.DEFAULT_FILTER : filter));		
		
		return filterJsonString;		
	}
	
	public Long getMaxDepthByGroupId(String id) throws GwanakException {			
		return repository.getMaxDepthByIdOfGroup(id);	
	}
	
	public HierarchyTitle insert(String hierarchyGroupId, HierarchyTitle insertTitle) {	
		
		HierarchyGroup group;
		
		if(insertTitle == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		if(insertTitle.getDepth() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Depth"));
		}
				
		if(repository.findOneByIdOfGroupAndDepth(hierarchyGroupId, insertTitle.getDepth()) != null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Depth"));
		}	
		
		if(!groupService.isAvailableDepth(hierarchyGroupId, insertTitle.getDepth(), null)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_INVALID_PARAMETER.setArgs("Depth"));			
		}
		
		if(isNull(HierarchyGroupService.findOneById(hierarchyGroupId))) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		group = HierarchyGroupService.findOneById(hierarchyGroupId);
		
		Date currentTime = new Date();
		
		insertTitle.setInserted(currentTime);
		insertTitle.setUpdated(currentTime);
		
		insertTitle.setGroup(group);		
		
		return repository.insert(insertTitle);
	}
	
	public HierarchyTitle update(String groupId, Long seq, HierarchyTitle updateTitle) {			
	
		HierarchyTitle origin = null;
		HierarchyTitle duplicate;
		
		if(updateTitle == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}		
		
		if(!groupService.isAvailableDepth(groupId, updateTitle.getDepth(), null)) {
			throw new GwanakException(Status.BAD_REQUEST, "Maximum depth exceeded.");		
		}
		
		updateTitle.setSeq(seq);
		updateTitle.setUpdated(new Date());		
		
		origin = repository.findOneByIdOfGroupAndSeq(groupId, updateTitle.getSeq());
		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}	
		
		duplicate = repository.findOneByIdOfGroupAndDepth(groupId, updateTitle.getDepth());
		
		if(duplicate != null && duplicate.getSeq() != origin.getSeq()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Depth"));
		}					
		
		MapStructMapper.INSTANCE.update(updateTitle, origin);	
			
		return repository.update(origin);		
	}
	
	public void delete(String hierarchyGroupId, Long seq) {
		HierarchyTitle origin = findOneByGroupIdAndSeq(hierarchyGroupId, seq);
		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}		
		
		repository.deleteBySeq(seq);				
	}
	
	public boolean checkByIdAndDepth(String id, Long depth) {				
		return repository.findOneByIdOfGroupAndDepth(id, depth) == null;
	}

}
