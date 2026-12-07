package org.eclipse.dex.server.demo.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.db.models.UserPermission;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.UserPermissionRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.modeshape.common.text.Inflector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserPermissionService {
	
	private static final Logger LOG = LoggerFactory.getLogger(UserPermissionService.class);
	
	private UserPermissionRepository repository;
	public final Inflector inflector  = new Inflector();
	
	public UserPermissionService() {
		repository = RepositoryInterceptor.generateRepository(UserPermissionRepository.class);
	}
	
	public ResultDataTable findAll(SearchParam searchParam) {						
		return repository.findAll(searchParam);		
	}	
	
	public UserPermission findOneBySeq(Long seq) {			
		return repository.findOneBySeq(seq);		
	}
	
	public UserPermission findOneById(String id) {	
		if (StringUtils.isBlank(id)) {				
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_INVALID_PARAMETER.setArgs("Id"));
		}
		
		return repository.findOneById(id);
	}
	
	public UserPermission findOneByIdAndName(String id, String name) {		
		return repository.findOneByIdAndName(id, name);
	}
	
	public Long countById(String AuthRightId) {
		return repository.countById(AuthRightId);
	}
	
	public UserPermission insert(UserPermission AuthRight) {	
		
		if (AuthRight == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}			
		
		// 동일한 AuthRight id 체크		
		if (countById(AuthRight.getId()) > 0) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Id"));
		}	
		
	    return repository.insert(AuthRight);	    
	}
	
	public UserPermission update(UserPermission update) {	
		UserPermission origin;
		
		if(update == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		if (update.getSeq() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Seq"));
		}
		
		origin = findOneBySeq(update.getSeq());	
		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		update.setUpdated(new Date());
		
		MapStructMapper.INSTANCE.update(update, origin);	
			
	    return repository.update(origin);	
	}
	
	public List<UserPermission> updateList(List<UserPermission> updateList) {
		
		List<UserPermission> result, beforeUpdate, exists;			
		Map<Long, UserPermission> convertedMap = new HashMap<>();
		Date current = new Date();		
		
		if(updateList == null || updateList.isEmpty()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		exists = (List<UserPermission>) repository.findAllBySeqIn(
				updateList.stream().map(x -> x.getSeq()).collect(Collectors.toList())).getData();
		
		if(exists == null || exists.isEmpty() || exists.size() != updateList.size()) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		beforeUpdate = new ArrayList<>();		
		convertedMap = exists.stream().collect(Collectors.toMap(UserPermission::getSeq, x -> x));		
		
		for(UserPermission p : updateList) {
			p.setUpdated(current);
			MapStructMapper.INSTANCE.update(p, convertedMap.get(p.getSeq()));		
			beforeUpdate.add(convertedMap.get(p.getSeq()));
		}
		
		try {
			result = repository.updateList(beforeUpdate);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}
		
		return result;
	}	
	
	public void deleteAllBySeqs(List<Long> seqList) {		
		repository.deleteBySeqIn(seqList);
	}
	
	public void deleteAllByIds(List<String> idList) {		
		repository.deleteByIdIn(idList);
	}
	
	public Map<Object, List<UserPermission>> findMatchPermissions(String column, String[] parameters) {		
		return repository.findAllByColumnAndParameters(column, parameters);	
	}	
}
