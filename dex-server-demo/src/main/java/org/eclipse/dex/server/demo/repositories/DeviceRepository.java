package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Tuple;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.interceptors.CustomFetch;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.eclipse.dex.server.registration.Registration;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
	
public interface DeviceRepository extends DefaultQuery<Device>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(DeviceRepository.class);
	
	public Device findOneById(String id);
	
	public Device findOneById(String id, Session sharedSession);
	
	public Device findOneBySeq(Long seq);
	
	public Device findOneBySeq(Long seq, Session sharedSession);
	
	public Device findOneByRegistrationId(String registrationId);	
	
	public Device findOneByRegistrationIdAndActive(String registrationId, boolean active);	
	
	public Device findOneByIdAndActive(String endpoint, boolean active);	
	
	public Device findOneByHostAddressAndActive(String hostAddress, boolean active);
	
	public Device update(Device update, Session sharedSession);
	
	public void deleteById(String id, Session sharedSession);
	
	public void deleteBySeq(Long seq);
	
	public void deleteBySeqIn(List<Long> seqs, Session sharedSession);
	
	//@CustomFetch({"domain", "type:left-outer-join", "extendValues:left-outer-join"}) // HHH000104: firstResult/maxResults specified with collection fetch; applying in memory!
	@CustomFetch({"domain", "type:left-outer-join"})
	public ResultDataTable findAll(SearchParam searchParam); 	
	
	public ResultDataTable findAllBySeqIn(List<Long> seqList);	
	
	public ResultDataTable findAllBySeqIn(List<Long> seqList, Session sharedSession);	
	
	public ResultDataTable findAllByIdIn(Set<String> endpoints);		
	
	public ResultDataTable findAllByIdOfHierarchyGroupOfDomainAndSeqOfDomainIn(String groupId, List<Long> seqList, SearchParam searchParam, LoginInfo loginInfo);
	
	public ResultDataTable findAllByIdOfHierarchyGroupOfTypeAndSeqOfTypeIn(String groupId, List<Long> seqList, SearchParam searchParam, LoginInfo loginInfo);
	
	public Long countById(String id);	
	
	//=======================================
	
	public ResultDataTable findAllByActive(boolean active);		
	
	public default List<Device> updateList(List<Device> updateList) throws Exception{	    
		
		List<Device> result = new ArrayList<>();	
		
		Session session = getSessionFactory().openSession();		
		session.beginTransaction();	
		
		try {			
			
			for (Device u : updateList) {			
				session.update(u);	
				result.add(u);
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

	public default Map<String, Long> getCountByConnectionState(Map<Long, String> condition, Map<Long, List<Long>> affectedMap, Session existSession) {
		final Map<Long, List<Long>> deepMapping = new HashMap<Long, List<Long>>();
		
		Session session = existSession == null ? getSessionFactory().openSession() : existSession;		
		List<Tuple> result = null;
		
		Map<String, Long> convertedResult = new HashMap<String, Long>();		
		
		try {
			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<Tuple> query = builder.createTupleQuery();	
		
			Root<Device> root = query.from(Device.class);	
			
			
			List<Predicate> orPredicates = new ArrayList<Predicate>();	
			Set<Long> affectedSum = new HashSet<Long>();

			condition.forEach((key,value) -> {				
				
				List<Long> affected = affectedMap.get(key);
				
				deepMapping.put(key, affected);
				
				switch(value) {
				case "connected":
					convertedResult.put(key+"/connected", 0l);
					orPredicates.add(builder.and(builder.in(root.get("domain").get("seq")).value(affected), builder.equal(root.get("active"), true)));
					break;
				case "disconnected":
					convertedResult.put(key+"/disconnected", 0l);
					orPredicates.add(builder.and(builder.in(root.get("domain").get("seq")).value(affected), builder.equal(root.get("active"), false)));
					break;
				case "all":
					convertedResult.put(key+"/connected", 0l);
					convertedResult.put(key+"/disconnected", 0l);
					
					affectedSum.addAll(affected);									
					break;
				default:
					LOG.info("Not supported.");;
				}
			});
			
			if(affectedSum.size() != 0) {
                orPredicates.add(builder.in(root.get("domain").get("seq")).value(affectedSum));
			}

			query.multiselect(root.get("domain").get("seq"), builder.selectCase().when(builder.equal(root.get("active"), true), "connected").otherwise("disconnected") , builder.count(root))	
			.where(builder.or(orPredicates.toArray(new Predicate[] {})))
			.groupBy(root.get("domain").get("seq"), root.get("active"));			
			
			TypedQuery<Tuple> q = session.createQuery(query);							
			result = q.getResultList();	

			for(Tuple t :result) {				
				String targetPath = null;
				
				for(Long a : deepMapping.keySet()) {
					if(deepMapping.get(a).contains(t.get(0))) {							
						targetPath = a + "/" + t.get(1);	
						convertedResult.put(targetPath, convertedResult.get(targetPath) + (Long)t.get(2));
					}
				}											
			}			
			
		} finally {
			if(existSession == null) {
				session.close();
			}	
		}					
		
		return convertedResult;
	}
	
	public default Device saveOrUpdate(Device saveOrUpdate){     
    	
    	Device rtnDevice = null;
    	
    	Session session = getSessionFactory().openSession(); 	
		session.beginTransaction();

 		try {				
 			session.saveOrUpdate(saveOrUpdate); 			
 			session.getTransaction().commit(); 			
 			
 			rtnDevice = saveOrUpdate;
 			
 		} catch (Exception e) { 	 			
 			session.getTransaction().rollback();     
 			e.printStackTrace();  		
 		} finally {
 			session.close();
 		}
 		
 		return rtnDevice;
    }
	
	public default Device changeToDeactive(String registrationId){
    	LOG.debug("Device deregistered. [ {} ]", registrationId);
    	
    	Device device = null;    	
    	
    	Session session = getSessionFactory().openSession();
    	session.beginTransaction();
 		
 		try { 			
 			
 			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<Device> query = builder.createQuery(Device.class);
			Root<Device> root = query.from(Device.class);	
			
			List<Predicate> andPredicates = new ArrayList<Predicate>();
			
			andPredicates.add(builder.equal(root.get("registrationId"), registrationId));							
				
			query.select(root).where(andPredicates.toArray(new Predicate[]{}));
			
			Query<Device> q = session.createQuery(query);			
			
			device = (Device)q.uniqueResult();		
 			
 			if(device!=null){ 				
 				device.setActive(false);
 				session.update(device); 			
 	 			session.getTransaction().commit();	 			
 			} 			
 			
 		} catch (Exception e) {
 			session.getTransaction().rollback();
            throw e;
 		} finally {
 			session.close();
 		}		
 		
 		return device;
    }	
	
}
