package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.ws.rs.core.Response;
import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.hibernate.Session;
import org.hibernate.query.Query;
	
public interface SecurityRepository extends DefaultQuery<HibSecurity>, SessionFactoryAccessable {

	public HibSecurity findOneBySecurityId(int id);
	public HibSecurity findOneByEndpoint(String endpoint);
	
	public void deleteBySecurityId(int id);
	
	public default Long findSecurityCount(Integer securityId, String endpoint, String identity) {		
		
		Session session = getSessionFactory().openSession();		
		Long countResults = null;
		
		try {			

			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery query = builder.createQuery(HibSecurity.class);	
			Root<HibSecurity> root = query.from(HibSecurity.class);			
			List<Predicate> andPredicates = new ArrayList<Predicate>();
			
			if(securityId != null) {				
				andPredicates.add(
						builder.equal(root.get("securityId"), securityId));
			}			
					
			if(endpoint != null && !"".equals(endpoint)) {				
				andPredicates.add(
						builder.equal(root.get("endpoint"), endpoint));
			}
			
			if(identity != null && !"".equals(identity)) {					
				andPredicates.add(
						builder.equal(root.get("identity"), identity));
			}	
			
			query.select(builder.count(root));
	
			if(andPredicates.size()>0) {				
				query.where(
						builder.and(andPredicates.toArray(new Predicate[] {})));
			}
			
			Query queryCount = session.createQuery(query);			
			
			countResults = (Long) queryCount.getSingleResult();			
			
		} finally {
			session.close();
		}
		
		return countResults;		 
	}
	
	//Multi default Delete HibSecurity	
	public default Response deleteHibSecuritys(int[] idList){
	    
		Session session = getSessionFactory().openSession();			
		session.beginTransaction();
		try {			
			for (int hibSecurityId : idList) {				
				HibSecurity delHibSecurity = findOneBySecurityId(hibSecurityId);
				if(delHibSecurity != null) {
					session.delete(delHibSecurity);					
				} else {					
					session.getTransaction().rollback();
					break;
				}
				
			}
			session.getTransaction().commit();
		
		} catch (Exception e) {
			session.getTransaction().rollback();		
			throw e;
		} finally {
			session.close();
		}

		return Response.noContent().build();
	}

}
