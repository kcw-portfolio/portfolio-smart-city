package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.ResourcePermission;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;


public interface ResourceAuthRepository extends DefaultQuery<ResourcePermission>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(ResourceAuthRepository.class);

	public ResultDataTable findAllByObjectAuthId(int objectId);
	
	public ResultDataTable findAllByObjectAuthIdAndIdIn(int objectId, List<Integer> ids);

	public ResourcePermission findOneByObjectAuthIdAndId(int objectId, int id);		
	
	public void deleteByObjectAuthId(Integer objectAuthId);
	
	public void deleteByObjectAuthIdAndId(Integer objectAuthId, Integer resourceAuthId);
	
	//Insert ResourceAuth
	public default ResourcePermission insertOrUpdate(ResourcePermission resourceAuth) throws Exception{		
		
		Session session = getSessionFactory().openSession();
		session.beginTransaction();				
		
		ResourcePermission rtnResourceAuth = null;
		
		ObjectMapper mapper = new ObjectMapper();	
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		
		try {				
			
			ResourcePermission temp;
			
			ResourcePermission oriResourceAuth = findOneByObjectAuthIdAndId(resourceAuth.getObjectAuthId(), resourceAuth.getId());
			
			if(oriResourceAuth == null) {
				session.save(resourceAuth);				
				temp = resourceAuth;
			} else {
				
				ResourcePermission finalResourceAuth = null;
				resourceAuth.setUpdated(new Date());				
				String updateJsonString = mapper.writeValueAsString(resourceAuth);
			
				finalResourceAuth = mapper.readerForUpdating(oriResourceAuth).readValue(updateJsonString);				
				session.update(finalResourceAuth);			
			
				temp = resourceAuth;
			}
			
			session.getTransaction().commit();	
			rtnResourceAuth = temp;				
		
		} catch (Exception e) {			
			session.getTransaction().rollback();		
			throw e;
		} finally {
			session.close();
		}

		return rtnResourceAuth;
	}	
	
	//Insert Multi ResourceAuth
	public default List<ResourcePermission> insertOrUpdateMulti(Integer objectAuthId, List<ResourcePermission> resourceAuthList) throws Exception{	
		
		Session session = getSessionFactory().openSession();
		session.beginTransaction();	
		
		
		ObjectMapper mapper = new ObjectMapper();	
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		
		List<ResourcePermission> rtnResourceAuthList = null;
		
		try {			
			List<ResourcePermission> temp = new ArrayList<ResourcePermission>();
			
			for (ResourcePermission resourceAuth : resourceAuthList) {
				
				if (resourceAuth == null) {
					throw new GwanakException(Status.BAD_REQUEST, "Invalid Request.");
				}
				
				resourceAuth.setObjectAuthId(objectAuthId);				
				
				ResourcePermission oriResourceAuth = findOneByObjectAuthIdAndId(resourceAuth.getObjectAuthId(), resourceAuth.getId());
				
				if(oriResourceAuth == null) {//Insert

					session.save(resourceAuth);						
					temp.add(resourceAuth);
					
				} else {							//Update
					ResourcePermission finalResourceAuth = null;
					resourceAuth.setUpdated(new Date());				
					String updateJsonString = mapper.writeValueAsString(resourceAuth);
					
					finalResourceAuth = mapper.readerForUpdating(oriResourceAuth).readValue(updateJsonString);				
					session.update(finalResourceAuth);
								
					temp.add(finalResourceAuth);
				}
			}
			
			session.getTransaction().commit();
			rtnResourceAuthList = temp;			
		
		} catch (Exception e) {			
			session.getTransaction().rollback();
			throw e;
		} finally {
			session.close();
		}

		return rtnResourceAuthList;
	}		
		
}
