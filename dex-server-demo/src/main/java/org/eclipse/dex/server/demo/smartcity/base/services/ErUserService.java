package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.repositories.ErUserRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ErUserService {

	private static final Logger LOG = LoggerFactory.getLogger(ErUserService.class);
	
	private ErUserRepository erUserRepository;
	
	public ErUserService() {
		this.erUserRepository = RepositoryInterceptor.generateRepository(ErUserRepository.class);
	}
	
	public User findOneById(String id) {
		return erUserRepository.findOneById(id);
	}

	public User test(String userID) {		
		return erUserRepository.test(userID);
	}
	
	public ResultDataTable findAll(SearchParam searchParam) {
		return erUserRepository.findAll(searchParam);
	}
	
}
