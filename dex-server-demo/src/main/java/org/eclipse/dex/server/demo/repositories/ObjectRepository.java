package org.eclipse.dex.server.demo.repositories;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public interface ObjectRepository extends DefaultQuery<ObjectDefinition>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(ObjectRepository.class);
	
	public ResultDataTable findAll(SearchParam param); 
	
	public ObjectDefinition findOneById(int id);		
	
	public ResultDataTable findAllByIdIn(List<Integer> ids);
	
	public void deleteByIdIn(List<Integer> ids);	
}
