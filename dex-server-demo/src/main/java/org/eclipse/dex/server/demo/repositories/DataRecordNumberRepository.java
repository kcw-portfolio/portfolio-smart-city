package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.eclipse.dex.server.demo.db.models.DataRecordNumber;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.hibernate.Session;
import org.hibernate.query.Query;

public interface DataRecordNumberRepository extends DefaultQuery<DataRecordNumber>, SessionFactoryAccessable{
	
	public default List<DataRecordNumber> findAllInPeriod(Date from, Date to, Integer objectId, Integer objectInstanceId, Integer resourceId, List<String> endpoints){
		
		List<DataRecordNumber> result = null;
		
		Session session = getSessionFactory().openSession();		
		
		try {			

			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<DataRecordNumber> query = builder.createQuery(DataRecordNumber.class);
			Root<DataRecordNumber> root = query.from(DataRecordNumber.class);	
			
			List<Predicate> andPredicates = new ArrayList<Predicate>();				
			
			andPredicates.add(builder.between(root.get("inserted"), from, to));
			
			andPredicates.add(builder.equal(root.get("objectId"), objectId));
			
			andPredicates.add(builder.equal(root.get("objectInstanceId"), objectInstanceId));
			
			andPredicates.add(builder.equal(root.get("resourceId"), resourceId));
			
			andPredicates.add(builder.in(root.get("endpoint")).value(endpoints));
			
			query.select(root).where(andPredicates.toArray(new Predicate[]{})).orderBy(builder.asc(root.get("inserted")));			
			
			Query<DataRecordNumber> q = session.createQuery(query);			
			
			result = q.getResultList();		
						
		} finally {
			session.close();
		}

		return result;
	}	
}
