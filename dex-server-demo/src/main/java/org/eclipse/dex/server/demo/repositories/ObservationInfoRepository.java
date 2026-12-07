package org.eclipse.dex.server.demo.repositories;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.ObservationInfo;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface ObservationInfoRepository extends DefaultQuery<ObservationInfo>, SessionFactoryAccessable {
	
	public static final Logger LOG = LoggerFactory.getLogger(ObservationInfoRepository.class);	
	
	public ObservationInfo findOneBySeq(Long seq);	
	
	public ObservationInfo findOneByEndpointAndPath(String endpoint, String path);
	
	public ResultDataTable findAllByEndpoint(String endpoint, SearchParam param);

	public void deleteByEndpoint(String endpoint);
	
	public void deleteByEndpoint(String endpoint, Session sharedSession);
	
	public void deleteByEndpointIn(List<String> endpoints, Session sharedSession);
	
	public void deleteBySeq(Long seq);
	
	public void deleteBySeqIn(List<Long> seqs);		
}
