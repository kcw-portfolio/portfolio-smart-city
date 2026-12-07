package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaInform;
import org.eclipse.dex.server.demo.smartcity.base.repositories.EliKmaInformRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EliKmaInformService {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliFoaForestMapService.class);
	
	private EliKmaInformRepository eliKmaInformRepository;
	
	public EliKmaInformService() {
		this.eliKmaInformRepository = RepositoryInterceptor.generateRepository(EliKmaInformRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return eliKmaInformRepository.findAll(searchParam);
	}

	public EliKmaInform findOneBySeq(Long seq) {
		return eliKmaInformRepository.findOneByseq(seq);
	}

}
