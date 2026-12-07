package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKhcAcc;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliKhcAccRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliKhcAccService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliKhcAccService.class);
	
	private EliKhcAccRepository eliKhcAccRepository;
	
	public EliKhcAccService() {
		this.eliKhcAccRepository = RepositoryInterceptor.generateRepository(EliKhcAccRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliKhcAccRepository.findAll(searchParam);
	}

	public EliKhcAcc findOneBySeq(Long seq) {
		return eliKhcAccRepository.findOneByseq(seq);
	}

}
