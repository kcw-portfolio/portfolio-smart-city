package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliNemFirs;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliNemFirsRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliNemFirsService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliNemFirsService.class);
	
	private EliNemFirsRepository eliNemFirsRepository;
	
	public EliNemFirsService() {
		this.eliNemFirsRepository = RepositoryInterceptor.generateRepository(EliNemFirsRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliNemFirsRepository.findAll(searchParam);
	}

	public EliNemFirs findOneBySeq(Long seq) {
		return eliNemFirsRepository.findOneByseq(seq);
	}

}
