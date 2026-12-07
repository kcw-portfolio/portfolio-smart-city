package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaDfsShrt;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliKmaDfsShrtRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliKmaDfsShrtService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliKmaDfsShrtService.class);
	
	private EliKmaDfsShrtRepository eliKmaDfsShrtRepository;
	
	public EliKmaDfsShrtService() {
		this.eliKmaDfsShrtRepository = RepositoryInterceptor.generateRepository(EliKmaDfsShrtRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliKmaDfsShrtRepository.findAll(searchParam);
	}

	public EliKmaDfsShrt findOneBySeq(Long seq) {
		return eliKmaDfsShrtRepository.findOneByseq(seq);
	}

}
