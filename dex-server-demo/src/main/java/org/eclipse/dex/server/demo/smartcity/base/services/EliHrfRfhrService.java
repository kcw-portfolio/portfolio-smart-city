package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliHrfRfhr;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliHrfRfhrRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliHrfRfhrService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliHrfRfhrService.class);
	
	private EliHrfRfhrRepository eliHrfRfhrRepository;
	
	public EliHrfRfhrService() {
		this.eliHrfRfhrRepository = RepositoryInterceptor.generateRepository(EliHrfRfhrRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliHrfRfhrRepository.findAll(searchParam);
	}

	public EliHrfRfhr findOneBySeq(Long seq) {
		return eliHrfRfhrRepository.findOneByseq(seq);
	}

}
