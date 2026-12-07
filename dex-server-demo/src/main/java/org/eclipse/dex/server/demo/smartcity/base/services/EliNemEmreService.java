package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliNemEmre;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliNemEmreRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliNemEmreService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliNemEmreService.class);
	
	private EliNemEmreRepository eliNemEmreRepository;
	
	public EliNemEmreService() {
		this.eliNemEmreRepository = RepositoryInterceptor.generateRepository(EliNemEmreRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliNemEmreRepository.findAll(searchParam);
	}

	public EliNemEmre findOneBySeq(Long seq) {
		return eliNemEmreRepository.findOneByseq(seq);
	}


}
