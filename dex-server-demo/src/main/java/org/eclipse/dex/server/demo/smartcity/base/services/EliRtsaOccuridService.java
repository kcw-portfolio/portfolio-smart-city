package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliRtsaOccurid;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliRtsaOccuridRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliRtsaOccuridService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliFoaForestMapService.class);
	
	private EliRtsaOccuridRepository eliRtsaOccuridRepository;
	
	public EliRtsaOccuridService() {
		this.eliRtsaOccuridRepository = RepositoryInterceptor.generateRepository(EliRtsaOccuridRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliRtsaOccuridRepository.findAll(searchParam);
	}

	public EliRtsaOccurid findOneBySeq(Long seq) {
		return eliRtsaOccuridRepository.findOneByseq(seq);
	}

}
