package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaAws10m;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliKmaAws10mRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliKmaAws10mService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliKmaAws10mService.class);
	
	private EliKmaAws10mRepository eliKmaAws10mRepository;
	
	public EliKmaAws10mService() {
		this.eliKmaAws10mRepository = RepositoryInterceptor.generateRepository(EliKmaAws10mRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliKmaAws10mRepository.findAll(searchParam);
	}

	public EliKmaAws10m findOneBySeq(Long seq) {
		return eliKmaAws10mRepository.findOneByseq(seq);
	}

}
