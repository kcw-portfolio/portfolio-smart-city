package org.eclipse.dex.server.demo.repositories;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface HierarchyGroupRepository extends DefaultQuery<HierarchyGroup>, SessionFactoryAccessable {
	
	public static final Logger LOG = LoggerFactory.getLogger(HierarchyGroupRepository.class);
	
	public HierarchyGroup findOneById(String id, Session session);
	public HierarchyGroup findOneBySeq(long seq, Session session);
	
	public default void delete(HierarchyGroup delete, Session sharedSession) {
		
		Session session = sharedSession == null ? getSessionFactory().openSession() : sharedSession;			
		boolean useSharedSession = sharedSession != null;		
		
		try {		
			
			if(!useSharedSession) {
				session.beginTransaction();
				delete = findOneBySeq(delete.getSeq(), session);
			}				
			
			List<HierarchyItem> allItems = delete.getAllItems();
			
			for(HierarchyItem hi : allItems) {
				List<Device> allDevice = hi.getDevices(); 
				List<Device> allTypeDevice = hi.getTypeDevice(); 
				List<User> allUser = hi.getUsers();
				
				for(Device d : allDevice) {
					session.delete(d);					
				}
				
				for(Device td : allTypeDevice) {
					session.delete(td);
				}				
				
				for(User u : allUser) {
					session.delete(u);				
				}					
			}						
			
			session.delete(delete);
			
			if(!useSharedSession) {
				session.getTransaction().commit();
			}
			
		} catch (Exception e) {
			if(!useSharedSession) {
				session.getTransaction().rollback();	
			}			
			throw e;
		} finally {
			if(!useSharedSession) {
				session.close();
			}			
		}	
	};
}
