package org.eclipse.dex.server.demo.auto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.eclipse.dex.core.node.LwM2mNode;
import org.eclipse.dex.core.node.LwM2mObject;
import org.eclipse.dex.core.node.LwM2mObjectInstance;
import org.eclipse.dex.core.node.LwM2mPath;
import org.eclipse.dex.core.node.LwM2mResource;
import org.eclipse.dex.core.observation.Observation;
import org.eclipse.dex.core.response.ObserveResponse;
import org.eclipse.dex.core.response.ReadResponse;
import org.eclipse.dex.core.util.Hex;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.DataRecordCurrentNumber;
import org.eclipse.dex.server.demo.db.models.DataRecordCurrentStr;
import org.eclipse.dex.server.demo.db.models.DataRecordNumber;
import org.eclipse.dex.server.demo.db.models.DataRecordStr;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.observation.ObservationListener;
import org.eclipse.dex.server.registration.Registration;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LwM2mDBRecorder implements DataRecorder {
	
	private static final Logger LOG = LoggerFactory.getLogger(LwM2mDBRecorder.class);
	
	private static Boolean run = false;
	
	private static DexServer server;
	
	private static boolean dataRecordOn = Boolean.parseBoolean(AppConfig.getProperties().getProperty("dataRecord"));
	private static boolean currentDataRecordOn = Boolean.parseBoolean(AppConfig.getProperties().getProperty("currentDataRecord"));
	
	private final ObservationListener observationListener = new ObservationListener() {

        @Override
        public void cancelled(Observation observation) {
        }

        @Override
        public void onResponse(Observation observation, Registration registration, ObserveResponse response) {          

            if (registration != null) {               
                saveAllDB(registration, observation.getPath(), response);       
            }
        }

        @Override
        public void onError(Observation observation, Registration registration, Exception error) {
            if (LOG.isWarnEnabled()) {
                LOG.warn(String.format("Unable to handle notification of [%s:%s]", observation.getRegistrationId(),
                        observation.getPath()), error);
            }
        }

        @Override
        public void newObservation(Observation observation, Registration registration) {
        }
    };
	
	public LwM2mDBRecorder() {	

	}	
	
	@Override
	public boolean runnable() {		
		return run;
	}	
	
	@Override
	public void setServer(DexServer server) {
		LwM2mDBRecorder.server = server;		
		LwM2mDBRecorder.server.getObservationService().addListener(observationListener);
		run = true;
	}

	@Override
	public void saveToCollectDB(Registration registration, LwM2mPath path, ReadResponse readResponse) {		
		if(!run || !dataRecordOn) {
			return;
		}
		
		List<DataRecord> dataRecords = convertToDataRecords(registration, path, readResponse);		
		
		if(dataRecords != null && !dataRecords.isEmpty()){	
			LwM2mPath lwM2mPath;
			for(DataRecord d : dataRecords) {
				lwM2mPath = new LwM2mPath(d.getObjectId(), d.getObjectInstanceId(), d.getResourceId(), d.getResourceInstanceId());
				
				if("string".equals(d.getValueType().toLowerCase()) || "opaque".equals(d.getValueType().toLowerCase())){				
					saveOrUpdate(DataRecordStr.class, d.getEndpoint(), lwM2mPath, new DataRecordStr(d));
				}else {										
					saveOrUpdate(DataRecordNumber.class, d.getEndpoint(), lwM2mPath, new DataRecordNumber(d));
				}	
			}						
		}		
	}

	@Override
	public void saveToCurrentDB(Registration registration, LwM2mPath path, ReadResponse readResponse) {
		if(!run || !currentDataRecordOn) {
			return;
		}
		
		List<DataRecord> dataRecords = convertToDataRecords(registration, path, readResponse);		
		
		if(dataRecords != null && !dataRecords.isEmpty()){		
			LwM2mPath lwM2mPath;
			for(DataRecord d : dataRecords) {	
				lwM2mPath = new LwM2mPath(d.getObjectId(), d.getObjectInstanceId(), d.getResourceId(), d.getResourceInstanceId());
				
				if("string".equals(d.getValueType().toLowerCase()) || "opaque".equals(d.getValueType().toLowerCase())){
					saveOrUpdate(DataRecordCurrentStr.class, d.getEndpoint(), lwM2mPath, new DataRecordCurrentStr(d));
				}else {				
					saveOrUpdate(DataRecordCurrentNumber.class, d.getEndpoint(), lwM2mPath, new DataRecordCurrentNumber(d));		
				}				
			}						
		}		
	}

	@Override
	public void saveAllDB(Registration registration, LwM2mPath path, ReadResponse readResponse) {
		List<DataRecord> dataRecords = convertToDataRecords(registration, path, readResponse);		
		
		Session session = HibernateUtil.getSession();
		session.beginTransaction();
		
		try {
			if(dataRecords != null && !dataRecords.isEmpty()){			
				LwM2mPath lwm2mPath;
				for(DataRecord d : dataRecords) {			
					lwm2mPath = new LwM2mPath(d.getObjectId(), d.getObjectInstanceId(), d.getResourceId(), d.getResourceInstanceId());
					
					if("string".equals(d.getValueType().toLowerCase()) || "opaque".equals(d.getValueType().toLowerCase())){					
						saveOrUpdate(DataRecordCurrentStr.class, d.getEndpoint(), lwm2mPath, new DataRecordCurrentStr(d), session);
						
						saveOrUpdate(DataRecordStr.class, d.getEndpoint(), lwm2mPath, new DataRecordStr(d), session);
					}else {						
						saveOrUpdate(DataRecordCurrentNumber.class, d.getEndpoint(), lwm2mPath, new DataRecordCurrentNumber(d), session);		
						
						saveOrUpdate(DataRecordNumber.class, d.getEndpoint(), lwm2mPath, new DataRecordNumber(d), session);
					}									
				}		
				
				session.getTransaction().commit();
			}
		}catch(Exception e) {
			session.getTransaction().rollback();
			LOG.error("Record Error : {}", e.getMessage());
		}finally {
			session.close();
		}		
	}
	
	private void saveOrUpdate(Object insert) {
		saveOrUpdate(null, null, null, insert, null);
	}
	
	private void saveOrUpdate(Object insert, Session sharedSession) {
		saveOrUpdate(null, null, null, insert, sharedSession);
	}
	
	private void saveOrUpdate(Class<?> type, String endpoint, LwM2mPath path, Object insert) {
		saveOrUpdate(type, endpoint, path, insert, null);
	}
	
	private void saveOrUpdate(Class<?> type, String endpoint, LwM2mPath path, Object insert, Session sharedSession) {
		
		Session session = sharedSession == null? HibernateUtil.getSession() : sharedSession;
		Object exist;
		
		if(sharedSession == null) {
			session.beginTransaction();		
		}	
		
		if(insert instanceof DataRecordCurrentNumber || insert instanceof DataRecordCurrentStr) {			
			exist = findOneByRecord(type, endpoint, path, session); 
			if(exist != null) {
				if(DataRecordCurrentNumber.class.equals(type)) {
					((DataRecordCurrentNumber)exist).setValue(((DataRecordCurrentNumber)insert).getValue());
					((DataRecordCurrentNumber)exist).setUpdated(new Date());
				}else {
					((DataRecordCurrentStr)exist).setValue(((DataRecordCurrentStr)insert).getValue());
					((DataRecordCurrentStr)exist).setUpdated(new Date());
				}
				insert = exist;
			}
		}
		
		try {			
            session.saveOrUpdate(insert);
            
            if(sharedSession == null) {
            	session.getTransaction().commit();      
            }                     
		}catch(Exception e) {
			if(sharedSession == null) {
				session.getTransaction().rollback();
			}
			throw e;
		}finally {
			if(sharedSession == null) {
				session.close();
			}			
		}
	}
	
	private Object findOneByRecord(Class<?> type, String endpoint, LwM2mPath path, Session sharedSession) {
		Object result = null;
		
		try {
			
			CriteriaBuilder builder = sharedSession.getCriteriaBuilder();
			CriteriaQuery<?> query = builder.createQuery(type);
			Root root = query.from(type);			
			
			List<Predicate> andPredicates = new ArrayList<Predicate>();				
			
			andPredicates.add(
					builder.equal(root.get("endpoint"), endpoint));
						
			andPredicates.add(
					builder.equal(root.get("objectId"), path.getObjectId()));
			
			andPredicates.add(
					builder.equal(root.get("objectInstanceId"), path.getObjectInstanceId()));
			
			andPredicates.add(
					builder.equal(root.get("resourceId"), path.getResourceId()));
			
			
			if(path.getResourceInstanceId() != null) {
				andPredicates.add(
						builder.equal(root.get("resourceInstanceId"), path.getResourceInstanceId()));
			}
						
			query.select(root).where(builder.and(andPredicates.toArray(new Predicate[] {})));

			Query q = sharedSession.createQuery(query);
			
			result = q.getSingleResult();
			
		}catch(NoResultException e) {
			
		}		
		
		return result;
	}

	private static List<DataRecord> convertToDataRecords(Registration registration, LwM2mPath rootPath, ReadResponse readResponse){
		
		List<DataRecord> result = null;		
		LwM2mNode content;		
		
		String endpoint = registration.getEndpoint();
		LwM2mPath path;
		
		if(readResponse.isFailure()) {
			return null;
		}
		
		content = readResponse.getContent();
		
		if(content instanceof LwM2mObject){
			
			LwM2mObject lwM2mObject = (LwM2mObject) content;
			Map<Integer, LwM2mObjectInstance> objectInstances = lwM2mObject.getInstances();
			
			for (Integer instanceId : objectInstances.keySet()) {
				path = rootPath;
				LwM2mNode reContent = objectInstances.get(instanceId);
				
				if(reContent instanceof LwM2mObjectInstance){						
					
					LwM2mObjectInstance instance = (LwM2mObjectInstance) reContent;
					Map<Integer, LwM2mResource> resources = instance.getResources();
					
					result = newDataRecordFromResource(endpoint, path.append(reContent.getId()), resources);						
				}				
			}		
		}else if(content instanceof LwM2mObjectInstance){
			LwM2mObjectInstance instance = (LwM2mObjectInstance) content;
			Map<Integer, LwM2mResource> resources = instance.getResources();
			result = newDataRecordFromResource(endpoint, rootPath, resources);				
		}else if(content instanceof LwM2mResource) {
			LwM2mResource resource = (LwM2mResource) content;
			
			result = newDataRecordFromResource(endpoint, rootPath, resource);			
		}
		
		return result;
	}
	
	private static List<DataRecord> newDataRecordFromResource(String endpoint, LwM2mPath path, Map<Integer, LwM2mResource> resources){
		List<DataRecord> result = new ArrayList<>();
		
		for (Integer key : resources.keySet()) {
			result.addAll(newDataRecordFromResource(endpoint, path, resources.get(key)));
		}
		
		return result;
	}
	
	private static List<DataRecord> newDataRecordFromResource(String endpoint, LwM2mPath path, LwM2mResource resource){
		
		List<DataRecord> result = new ArrayList<>();
		LwM2mPath resPath;		
		Object value;
		
		if(resource.isMultiInstances()){			
			Map<Integer, ?> resources = resource.getValues();
			for (Integer key : resources.keySet()) {
				
				resPath = path.append(key);	
				value = resources.get(key);			
				
				switch(resource.getType()) {
				case OPAQUE:
					value = Hex.encodeHexString((byte[])value);
					break;
				case BOOLEAN:
					value = (boolean)value ? 1 : 0;					
					break;
				case TIME:
					value = ((Date)value).getTime();
					break;
				default:
					
				}
				
				value = value.toString();		
				
				result.add(new DataRecord(endpoint, null,
						resPath.getObjectId(), resPath.getObjectInstanceId(), resPath.getResourceId(), resPath.getResourceInstanceId(),
						(String)value, resource.getType().name()));
			}	
			
		}else {	
			
			value = resource.getValue();	
			
			switch(resource.getType()) {
			case OPAQUE:
				value = Hex.encodeHexString((byte[])value);
				break;
			case BOOLEAN:
				value = (boolean)value ? 1 : 0;					
				break;
			case TIME:
				value = ((Date)value).getTime();
				break;
			default:
				
			}
			
			value = value.toString();		
			
			result.add(new DataRecord(endpoint, null,
					path.getObjectId(), path.getObjectInstanceId(), resource.getId(), 0,
					(String)value, resource.getType().name()));
		}		
		
		return result;
	}

}
