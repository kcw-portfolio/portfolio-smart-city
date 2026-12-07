package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.Setting;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
	
public interface CommonRepository extends DefaultQuery<Setting>, SessionFactoryAccessable {
		
	public ResultDataTable findAllByClassification(String classification);	
	public Setting findOneByClassificationAndKey(String classification, String key);
	public Setting findOneBySeq(long seq); 
	
	public void deleteBySeq(long seq);
	public void deleteByClassification(String classification);
	public void deleteByClassificationAndKey(String Classification, String key);
}
