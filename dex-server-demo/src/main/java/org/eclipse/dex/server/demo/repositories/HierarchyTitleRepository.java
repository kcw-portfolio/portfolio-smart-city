package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.HierarchyTitle;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;


public interface HierarchyTitleRepository extends DefaultQuery<HierarchyTitle>, SessionFactoryAccessable {	
	
	public HierarchyTitle findOneBySeq(long seq, Session reuse_session);
	public HierarchyTitle findOneByIdOfGroupAndSeq(String id, long seq);	
	public HierarchyTitle findOneByIdOfGroupAndDepth(String id, long depth);

	public ResultDataTable findAllByIdOfGroup(String id, SearchParam searchParam);		
	public Long getMaxDepthByIdOfGroup(String id);	

	public void deleteBySeq(long seq);
	
}