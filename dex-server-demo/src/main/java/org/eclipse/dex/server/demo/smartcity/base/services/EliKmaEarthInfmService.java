package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaEarthInfm;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliKmaEarthInfmRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliKmaEarthInfmService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliKmaEarthInfmService.class);
	
	private EliKmaEarthInfmRepository eliKmaEarthInfmRepository;
	
	public EliKmaEarthInfmService() {
		this.eliKmaEarthInfmRepository = RepositoryInterceptor.generateRepository(EliKmaEarthInfmRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliKmaEarthInfmRepository.findAll(searchParam);
	}

	public EliKmaEarthInfm findOneBySeq(Long seq) {
		return eliKmaEarthInfmRepository.findOneByseq(seq);
	}

}
