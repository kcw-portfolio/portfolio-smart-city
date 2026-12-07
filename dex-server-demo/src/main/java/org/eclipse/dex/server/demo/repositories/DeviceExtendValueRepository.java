package org.eclipse.dex.server.demo.repositories;

import java.util.List;
import org.eclipse.dex.server.demo.db.models.DeviceExtendValue;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
	
public interface DeviceExtendValueRepository extends DefaultQuery<DeviceExtendValue>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(DeviceExtendValueRepository.class);	
	
	public void deleteBySeqOfEndpointIn(List<Long> seqs, Session sharedSession);
	
}
