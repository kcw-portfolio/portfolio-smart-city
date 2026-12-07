package org.eclipse.dex.server.demo.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.LogApisRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogApisService {
	
	private static final Logger LOG = LoggerFactory.getLogger(LogApisService.class);

	private LogApisRepository repository;
	
	public LogApisService() {
		repository = RepositoryInterceptor.generateRepository(LogApisRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		// TODO Auto-generated method stub
		return repository.findAll(searchParam);
	}

}
