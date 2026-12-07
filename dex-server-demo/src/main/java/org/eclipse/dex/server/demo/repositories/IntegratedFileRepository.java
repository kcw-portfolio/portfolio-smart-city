package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.IntegratedFile;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface IntegratedFileRepository extends DefaultQuery<IntegratedFile>, SessionFactoryAccessable {
	
	public static final Logger LOG = LoggerFactory.getLogger(IntegratedFileRepository.class);

	public ResultDataTable findAll(SearchParam searchParam);
	
	public IntegratedFile findOneByKey(String key);
	
	public IntegratedFile findOneByKey(String key, Session sharedSession);	
	
	public IntegratedFile update(IntegratedFile update, Session sharedSession);	

	public Long countByKey(String key);	

}
