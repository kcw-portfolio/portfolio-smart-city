package org.eclipse.dex.server.demo.repositories;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public interface ResourceRepository extends DefaultQuery<ResourceDefinition>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(ResourceRepository.class);

	public ResultDataTable findAll(SearchParam searchParam);
	
	public ResultDataTable findAllByIdOfObject(int objectId, SearchParam searchParam);
	
	public ResourceDefinition findOneByIdOfObjectAndId(int objectId, int resourceId);		
	
	public void deleteByIdOfObjectAndId(int objectId, int id);
	
	public void deleteByIdOfObjectAndIdIn(int objectId, List<Integer> ids);	
	
}
