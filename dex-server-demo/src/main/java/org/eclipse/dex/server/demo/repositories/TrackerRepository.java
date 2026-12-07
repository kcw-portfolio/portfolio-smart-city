package org.eclipse.dex.server.demo.repositories;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.Tracker;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

	
public interface TrackerRepository extends DefaultQuery<Tracker>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(TrackerRepository.class);
	
	public Tracker findOneById(Long id);		
	
	public void deleteByIdIn(List<Long> idList);
}
