package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.dex.server.demo.db.models.UserPermission;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
	
public interface UserPermissionRepository extends DefaultQuery<UserPermission>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(UserPermissionRepository.class);
	
	public UserPermission findOneById(String id);	
	
	public UserPermission findOneBySeq(Long seq);		

	public UserPermission findOneByIdAndName(String id, String name);	
	
	public ResultDataTable findAllBySeqIn(List<Long> seqList);
	
	public Long countById(String id);
	
	public void deleteBySeqIn(List<Long> seqList);		
	
	public void deleteByIdIn(List<String> idList);		
	
	public default List<UserPermission> updateList(List<UserPermission> updateList) throws Exception{	    
		
		List<UserPermission> result = new ArrayList<>();	
		
		Session session = getSessionFactory().openSession();		
		session.beginTransaction();	
		
		try {			
			
			for (UserPermission uptUserPermission : updateList) {			
				session.update(uptUserPermission);	
				result.add(uptUserPermission);
			}
			
			session.getTransaction().commit();				
		} catch (Exception e) {			
			session.getTransaction().rollback();
			result = null;
			throw e;
		} finally {
			session.close();
		}

		return result;
	}
}
