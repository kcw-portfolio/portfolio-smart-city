package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.db.models.UserPermission;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface UserLevelRepository extends DefaultQuery<UserLevel>, SessionFactoryAccessable {	

	public static final Logger LOG = LoggerFactory.getLogger(UserLevelRepository.class);
	
	public UserLevel findOneById(Long id);

	public UserLevel findOneByName(String name);	
	
	public ResultDataTable findAllByIdIn(List<Long> id);
	
	public ResultDataTable findAllByIdIn(List<Long> id, Session sharedSession);
	
	public default void deleteByIdIn(List<Long> idList) {
		
		Session session = getSessionFactory().openSession();
		session.beginTransaction();	
		
		try {
			
			List<UserLevel> origins = (List<UserLevel>) findAllByIdIn(idList, session).getData();		
			
			for(UserLevel ul : origins) {
				for(User u : ul.getUsers()) {
					if(u.getDomain() != null && u.getDomain().getHierarchyGroup().getUnclassified() != null) {
						u.setDomain(new HierarchyItem(u.getDomain().getHierarchyGroup().getUnclassified().getSeq()));	
					}					
				}
				
				session.delete(ul);
			}
			
			session.getTransaction().commit();
			
		}catch(Exception e){
			session.getTransaction().rollback();
			throw e;
		}finally {
			session.close();
		}				
	}
	
	public default List<UserLevel> updateList(List<UserLevel> updateList) throws Exception{	    
		
		List<UserLevel> result = new ArrayList<>();	
		
		Session session = getSessionFactory().openSession();		
		session.beginTransaction();	
		
		try {			
			
			for (UserLevel uptUserPermission : updateList) {			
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

	public UserLevel findOneBySeq(Long seq);

	public ResultDataTable findAllBySeqIn(List<Long> seqList);

	public void deleteBySeqIn(List<Long> seqList);
}
