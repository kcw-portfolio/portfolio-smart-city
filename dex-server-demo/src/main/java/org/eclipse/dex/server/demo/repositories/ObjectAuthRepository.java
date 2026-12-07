package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.ObjectPermission;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;


public interface ObjectAuthRepository extends DefaultQuery<ObjectPermission>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(ObjectAuthRepository.class);

	
	public ResultDataTable findAll(SearchParam param);
	public ResultDataTable findAllByIdIn(List<Integer> ids);
	public ObjectPermission findOneById(int id);	
	
	public void deleteByIdIn(List<Integer> ids);

	
	//Insert Or Update ObjectAuth
	public default ObjectPermission insertOrUpdate(ObjectPermission objectAuth) throws Exception{
	    
		Session session = getSessionFactory().openSession();
		session.beginTransaction();		
			
		Integer id = null;
		ObjectPermission rtnObjectAuth = null;		

		ObjectMapper mapper = new ObjectMapper();	
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		
		try {	
			
			ObjectPermission oriObjectAuth = findOneById(objectAuth.getId());
			ObjectPermission temp;
			
			if(oriObjectAuth == null) {
				id = (int) session.save(objectAuth);	 	   
			    
			    objectAuth.setId(id);			    
			    temp = objectAuth;
			    
			} else {
				
				objectAuth.setUpdated(new Date());
				String updateJsonString = mapper.writeValueAsString(objectAuth);
			
				ObjectPermission finalObjectAuth = mapper.readerForUpdating(oriObjectAuth).readValue(updateJsonString);			
				
				session.update(finalObjectAuth);				
				temp = finalObjectAuth;
			}	
			
			session.getTransaction().commit();
			
			rtnObjectAuth = temp;			
		
		} catch (Exception e) {		
			session.getTransaction().rollback();
			throw e;
		} finally {
			session.close();
		}

		return rtnObjectAuth;
	}
	
	//Insert Or Update Multi ObjectAuth
	public default List<ObjectPermission> insertOrUpdateMulti(List<ObjectPermission> objectAuthList) throws Exception{
	    
		Session session = getSessionFactory().openSession();
		session.beginTransaction();			
		
		Integer id = null;
		
		ObjectMapper mapper = new ObjectMapper();	
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		
		List<ObjectPermission> rtnObjectAuthList = null;
		
		try {
			List<ObjectPermission> tempResult = new ArrayList<ObjectPermission>();
			
			for (ObjectPermission objectAuth : objectAuthList) {
				
				
				if (objectAuth == null) {
					throw new GwanakException(Status.BAD_REQUEST, "ObjectPermission not exist.");
				}
				
				ObjectPermission oriObjectAuth = findOneById(objectAuth.getId());
				
				if(oriObjectAuth == null) {
					id = (int) session.save(objectAuth);
				    LOG.debug("Success Insert ObjectAuth");	
				    objectAuth.setId(id);
				    tempResult.add(objectAuth);
				} else {
					ObjectPermission finalObjectAuth = null;
					objectAuth.setUpdated(new Date());
					String updateJsonString = mapper.writeValueAsString(objectAuth);
					LOG.debug("updateJsonString : " + updateJsonString);
					finalObjectAuth = mapper.readerForUpdating(oriObjectAuth).readValue(updateJsonString);				
					session.update(finalObjectAuth);
					
					LOG.debug("Success Update ObjectAuth");					
					tempResult.add(finalObjectAuth);
				}
			}
			
			session.getTransaction().commit();	
			
			rtnObjectAuthList = tempResult;
		
		} catch (Exception e) {			
			session.getTransaction().rollback();
			throw e;
		} finally {
			session.close();
		}

		return rtnObjectAuthList;
	}
	
	//all clear
	public default void deleteDefineAuthAll(){
	    
		Session session = getSessionFactory().openSession();	
		session.beginTransaction();
		
		try {			
			Query query = session.createQuery(" DELETE ObjectPermission ");
			int result = query.executeUpdate();	
			
			if(result >= 0 ) {				
				query = session.createQuery(" DELETE ResourcePermission ");
				result = query.executeUpdate();	
				if(result >= 0 ) {					
					session.getTransaction().commit();
					LOG.debug("Success Delete All");
				} else {
					session.getTransaction().rollback();
					LOG.debug("Fail Delete Resource All");
				}
			} else {				
				session.getTransaction().rollback();
				LOG.debug("Fail Delete Object All");
			}
		
		} catch (Exception e) {
			session.getTransaction().rollback();
			throw e;
		} finally {
			session.close();
		}		
	}	
}
