package org.eclipse.dex.server.demo.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.enums.InternalValue;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.UserLevelRepository;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserLevelService {

	private static final Logger LOG = LoggerFactory.getLogger(UserLevelService.class);
	private UserLevelRepository repository;
	
	public UserLevelService() {
		repository = RepositoryInterceptor.generateRepository(UserLevelRepository.class);
	}
	
	public ResultDataTable findAll(SearchParam searchParam, LoginInfo loginInfo) {					
		
		ResultDataTable result = repository.findAll(searchParam);	
		
		if(result != null && loginInfo != null) {
			result.setData(result.getData().stream()
					.filter(level -> ((UserLevel)level).getId() <= loginInfo.getUserLevelId()).collect(Collectors.toList()));
		}		
		
		return result;
	}	
	
	public UserLevel findOneById(long id) {				
		return repository.findOneById(id);
	}
	
	public UserLevel findOneByName(String name) {				
		return repository.findOneByName(name);
	}
	
	public UserLevel insert(UserLevel authLevel) {	 
		if(authLevel== null){	        
	        throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
	    }	
		
		if(authLevel.getId() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Id"));
		}
		
	    return repository.insert(authLevel);
	}
	
	public UserLevel update(UserLevel update, LoginInfo loginInfo) {		
		
		UserLevel origin;
		
		if(update.getId() == null) {
			origin = findOneBySeq(update.getSeq());
		} else {
			origin = findOneById(update.getId());
		}

		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		if(loginInfo != null && loginInfo.isLimitedUser() && update.getId() > loginInfo.getUserLevelId()){
			throw new GwanakException(Status.FORBIDDEN, ApiErrorMessage.BAD_REQUEST_TARGET_IMPOSSIBLE); 	 	    	
	    }	
		
		update.setUpdated(new Date());		
		
		MapStructMapper.INSTANCE.update(update, origin);
			
	    return repository.update(origin);
	}	
	
	public List<UserLevel> updateList(List<UserLevel> updateList) {
		
		List<UserLevel> result, beforeUpdate, exists;			
		Map<Long, UserLevel> convertedMap = new HashMap<>();
		Date current = new Date();				
		
		if(updateList == null || updateList.isEmpty()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		exists = (List<UserLevel>) repository.findAllByIdIn(
				updateList.stream().map(x -> x.getId()).collect(Collectors.toList())).getData();
		
		if(exists == null || exists.isEmpty() || exists.size() != updateList.size()) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		beforeUpdate = new ArrayList<>();
		
		convertedMap = exists.stream().collect(Collectors.toMap(UserLevel::getId, x -> x));		
		
		for(UserLevel p : updateList) {
			p.setUpdated(current);
			MapStructMapper.INSTANCE.update(p, convertedMap.get(p.getId()));				
			beforeUpdate.add(convertedMap.get(p.getId()));
		}
		
		try {
			result = repository.updateList(beforeUpdate);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}
		
		return result;
	}
	
	public Map<Object, List<UserLevel>> findMatched(String column, String[] parameters) {		
		return repository.findAllByColumnAndParameters(column, parameters);	
	}	
	
	public void delete(List<Long> seqList) {	    
		
//		List<UserLevel> origins = (List<UserLevel>) repository.findAllByIdIn(seqList).getData();
		List<UserLevel> origins = (List<UserLevel>) repository.findAllBySeqIn(seqList).getData();
		
		for(UserLevel level : origins) {
			if(level.getId() >= InternalValue.ADMINISTRATOR_LEVEL.getValue() || level.getId() == InternalValue.USER_LEVEL.getValue()) {
				throw new GwanakException(Status.FORBIDDEN, ApiErrorMessage.BAD_REQUEST_TARGET_IMPOSSIBLE);		
			}	
		}	
		
//		repository.deleteByIdIn(seqList);	
		repository.deleteBySeqIn(seqList);
	}
	
	public boolean isExist(long id) {
		boolean result = false;	
		
		if(repository.findOneById(id) == null){
			result = true;
		}		
		
		return result;
	}

	public UserLevel findOneBySeq(Long seq) {
		// TODO Auto-generated method stub
		return repository.findOneBySeq(seq);
	}
}
