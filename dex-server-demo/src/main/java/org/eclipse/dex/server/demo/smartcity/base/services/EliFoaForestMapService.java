package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliFoaForestMap;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliFoaForestMapRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliFoaForestMapService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliFoaForestMapService.class);
	
	private EliFoaForestMapRepository eliFoaForestMapRepository;
	
	public EliFoaForestMapService() {
		this.eliFoaForestMapRepository = RepositoryInterceptor.generateRepository(EliFoaForestMapRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliFoaForestMapRepository.findAll(searchParam);
	}

	public EliFoaForestMap findOneBySeq(Long seq) {
		return eliFoaForestMapRepository.findOneByseq(seq);
	}

}
