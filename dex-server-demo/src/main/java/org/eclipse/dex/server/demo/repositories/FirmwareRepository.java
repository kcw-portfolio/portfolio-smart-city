package org.eclipse.dex.server.demo.repositories;

import java.util.List;
import org.eclipse.dex.server.demo.db.models.Firmware;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
	
public interface FirmwareRepository extends DefaultQuery<Firmware>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(FirmwareRepository.class);	

	public Firmware findOneBySeq(Long seq);
	
	public ResultDataTable findAllBySeqIn(List<Long> seqList);
	
	public ResultDataTable findAllBySeqIn(List<Long> seqList, Session sharedSession);

	public ResultDataTable findAll(SearchParam searchParam);
	
	public Firmware insert(Firmware insert, Session sharedSession);

	public void deleteBySeqIn(List<Long> seqList);	
}
