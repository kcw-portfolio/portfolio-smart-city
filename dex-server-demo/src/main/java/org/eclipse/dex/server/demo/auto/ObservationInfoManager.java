package org.eclipse.dex.server.demo.auto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import javax.persistence.NoResultException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.core.observation.Observation;
import org.eclipse.dex.core.request.ObserveRequest;
import org.eclipse.dex.core.response.ErrorCallback;
import org.eclipse.dex.core.response.ObserveResponse;
import org.eclipse.dex.core.response.ResponseCallback;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.ObservationInfo;
import org.eclipse.dex.server.demo.enums.ObservationRemove;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.registration.Registration;
import org.eclipse.dex.server.registration.RegistrationListener;
import org.eclipse.dex.server.registration.RegistrationUpdate;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ObservationInfoManager {
	
	private static final Logger LOG = LoggerFactory.getLogger(ObservationInfoManager.class);   

    private DexServer server;

	private ExecutorService threadPool = Executors.newFixedThreadPool(30);	
	private Map<String, ObservationInfo> observationListFromFile = new HashMap<String, ObservationInfo>();
	
	private static Map<String, Map<String, ObservationInfo>> inMemoryMappingTable = new HashMap<String, Map<String, ObservationInfo>>();
	
	private final RegistrationListener registrationListener = new RegistrationListener() {
		
        @Override
        public void registered(Registration registration, Registration previousReg,
                Collection<Observation> previousObsersations) {
        	
			if(Boolean.parseBoolean(AppConfig.getProperties().getProperty("startObserve"))) {
				startSavedObservationByClient(registration);
			}
        }

        @Override
        public void updated(RegistrationUpdate update, Registration updatedRegistration,
                Registration previousRegistration) {           
        }

        @Override
        public void unregistered(Registration registration, Collection<Observation> observations, boolean expired,
                Registration newReg) {           
        }	
    };  
   
        
	public ObservationInfoManager(DexServer server) {
		this.server = server;	
		server.getRegistrationService().addListener(registrationListener);		
		
		if(Boolean.parseBoolean(AppConfig.getProperties().getProperty("startObserve"))) {
			String resourceList = AppConfig.getProperties().getProperty("autoObservationPath");
			resourceList = resourceList.replaceAll(" ", "");
			
			String[] splited = resourceList.split(",");
			
			for(String path : splited) {			
				if(path.length() != 0) {							
					observationListFromFile.put(path, new ObservationInfo(null, path, true, false));
				}				
			}	
			
			String watchs = AppConfig.getProperties().getProperty("autoWatchPath");
			
			if(watchs != null) {
				watchs = watchs.replaceAll(" ", "");
				splited = watchs.split(",");
				
				for(String path : splited) {			
					if(path.length() != 0) {	
						if(observationListFromFile.containsKey(path)) {
							observationListFromFile.get(path).setWatch(true);
						}else {
							observationListFromFile.put(path, new ObservationInfo(null, path, null, true));				
						}						
					}				
				}	
			}				
		}
	}
	
	public List<ObservationInfo> getAllObservationInfo(){
		
		Session session = HibernateUtil.getSession();	
		List<ObservationInfo> list = new ArrayList<ObservationInfo>();
		
		try {
			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<ObservationInfo> query = builder.createQuery(ObservationInfo.class);	       	 		
			Root<ObservationInfo> root = query.from(ObservationInfo.class);	
			
			query.select(root);
			
			Query<ObservationInfo> q = session.createQuery(query);			
			
			list = q.getResultList();		
			
		} catch (Exception e) {
			LOG.error("All ObservationInfo get failed : " + e.getMessage());			
		} finally {
			session.close();
		}
		
		return list;
	}	

	public List<ObservationInfo> getObservationInfoByEndpoint(String endpoint){
		
		Session session = HibernateUtil.getSession();	
		List<ObservationInfo> list = null;
		
		try {
			
			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<ObservationInfo> query = builder.createQuery(ObservationInfo.class);	
			Root<ObservationInfo> root = query.from(ObservationInfo.class);			
			List<Predicate> predicates = new ArrayList<Predicate>();		
					
			predicates.add(
					builder.equal(root.get("endpoint"), endpoint));			
			
			query.select(root)
       	 		 .where(predicates.toArray(new Predicate[]{}));			
		
			Query<ObservationInfo> q = session.createQuery(query);			
			
			list = q.getResultList();			
			
		} finally {
			session.close();
		}
		
		return list;
	}		

	public void startSavedObservationByClient(final Registration registration){
		
		threadPool.execute(new Runnable() {

			@Override
			public void run() {
				List<ObservationInfo> list = getObservationInfoByEndpoint(registration.getEndpoint());
				Map<String, ObservationInfo> dbMap = list.stream().collect(Collectors.toMap(x -> x.getEndpoint() + x.getPath(), z -> z));
				
				List<String> pathListInDB = list.stream().map(x -> x.getPath()).collect(Collectors.toList());
				
				observationListFromFile.forEach((key, data) -> {
					ObservationInfo tempInfo = data;
					ObservationInfo exist;
					if(!dbMap.containsKey(registration.getEndpoint() + "/" + key)) {
						list.add(new ObservationInfo(registration.getEndpoint(), tempInfo.getPath(), tempInfo.isObserve(), tempInfo.isWatch()));
					}else {
						exist = dbMap.get(registration.getEndpoint() + "/" + key);						
						exist.setObserve(tempInfo.isObserve());
						exist.setWatch(tempInfo.isWatch());
					}		
					
					saveOrUpdate(registration.getEndpoint(), key, tempInfo.isObserve(), tempInfo.isWatch());					
				});					
				
				try {					
					for (ObservationInfo observationInfo : list) {							
						sendObserveRequestAsync(registration, observationInfo);						
						Thread.sleep(50);
						//sleep(10);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}				
			}});
	}
	
	public void startSavedObservation(){
		
		threadPool.execute(new Runnable() {

			@Override
			public void run() {								

				try {
					
					List<ObservationInfo> savedObservationInfos = getAllObservationInfo();
					
					for(ObservationInfo info : savedObservationInfos) {
						ObservationInfoManager.addNewDataToMemoryTable(info);
					}
					
					for (ObservationInfo observationInfo : savedObservationInfos) {

						Registration registration = server.getRegistrationService().getByEndpoint(observationInfo.getEndpoint());
						
						if(registration != null) {
							sendObserveRequestAsync(registration, observationInfo);					
							Thread.sleep(30);										
						}						
					}
				} catch (Exception e) {
					LOG.error("Initial observation failure : {}", e.getMessage());					
				}				
			}});
	}

	
	//****************************************	
	private void sendObserveRequestAsync(final Registration registration, final ObservationInfo observationInfo) {
		if (registration != null) {
			ObserveRequest request = new ObserveRequest(observationInfo.getPath());
//			ObserveResponse cResponse = server.send(registration, request, 2000);					
		
			server.send(registration, request, 2000, new ResponseCallback<ObserveResponse>() {
			    @Override
			    public void onResponse(ObserveResponse response) {
			        // process response
			    	LOG.debug("ObserveRequest Success : {}", response.getContent());
			    };
			}, new ErrorCallback() {		
			    @Override
			    public void onError(Exception e) {			       
			    	LOG.info("ObserveRequest failed : {}", e.getMessage());
			    }
			});               	
        } 
	}	
	
	private static void delete(ObservationInfo info){		

    	Session session = HibernateUtil.getSession();
 		session.beginTransaction(); 			
		
		try {					
			
			session.delete(info);
			session.getTransaction().commit();				
		} catch(Exception e) {
			LOG.error("ObservationInfo remove failed : {}", e.getMessage());
			session.getTransaction().rollback();			
			throw e;
		} finally {
			session.close();
		}	
		
    }
	
	private static ObservationInfo insert(ObservationInfo info){

    	Session session = HibernateUtil.getSession();
 		session.beginTransaction();
 		
 		ObservationInfo inserted = null;
 		Long seq = null;
		
		try {
					
			seq = (Long) session.save(info);
			session.getTransaction().commit();
			
			info.setSeq(seq);
			
			inserted = info;	
			
		} catch(Exception e) {
			LOG.error("ObservationInfo insert failed : {}", e.getMessage());
			session.getTransaction().rollback();			
			throw e;
		} finally {
			session.close();
		}
		
		return inserted;
    }
	
	private static ObservationInfo update(ObservationInfo info){

    	Session session = HibernateUtil.getSession();
 		session.beginTransaction();
 		
 		ObservationInfo updated = null; 		
		
		try {
					
			session.update(info);
			session.getTransaction().commit();
			
			updated = info;
			
		} catch(Exception e) {
			LOG.error("ObservationInfo update failed : {}", e.getMessage());
			session.getTransaction().rollback();
			throw e;
		} finally {
			session.close();
		}
		
		return updated;
    }
	
	
	public static ObservationInfo findOneByEndpointAndPath(String endpoint, String path, Session exist){
		
		Session session = exist == null ? HibernateUtil.getSession() : exist;
		ObservationInfo find = null;
		
		try {
			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<ObservationInfo> query = builder.createQuery(ObservationInfo.class);	
			Root<ObservationInfo> root = query.from(ObservationInfo.class);			
			List<Predicate> predicates = new ArrayList<Predicate>();		
					
			predicates.add(
					builder.equal(root.get("endpoint"), endpoint));
			predicates.add(
					builder.equal(root.get("path"), path));		
			
			query.select(root)
       	 		 .where(predicates.toArray(new Predicate[]{}));			
		
			Query<ObservationInfo> q = session.createQuery(query);			
			
			find = q.getSingleResult();
			
		} catch(NoResultException ne) {
			LOG.debug("No result.");
		} finally {
			if(exist == null) {
				session.close();
			}			
		}
		
		return find;
	}	
	
	public static boolean saveOrUpdate(String endpoint, String path, Boolean observe, Boolean watch) {
		ObservationInfo data = null;		
		
		if(!path.startsWith("/")) {
			path = "/" + path;
		}		
		
		data = findOneFromMemory(endpoint,path);			
		
		if(data != null) {
			if(observe != null) {
				data.setObserve(observe);				
			}
			
			if(watch != null) {
				data.setWatch(watch);				
			}				
			
			update(data);			
		}else {			
			data = new ObservationInfo(endpoint, path, observe, watch);		
			insert(data);
			addNewDataToMemoryTable(data);			
		}
		
		return true;
	}	
	
	public static void removeByEndpoint(String endpoint) {
		inMemoryMappingTable.remove(endpoint);
	}
	
	public static void remove(String endpoint, String path, ObservationRemove type) throws GwanakException {
		boolean deleteable = false;
		ObservationInfo exist;		
		
		if(!path.startsWith("/")) {
			path = "/" + path;
		}
		
		exist = findOneFromMemory(endpoint, path);
		if(exist == null) {
			throw new GwanakException(Status.BAD_REQUEST, "ObservationInfo not exist.");
		}					
		
		switch(type) {
		case WATCH:
			if(!exist.isObserve()) {
				deleteable = true;						
			}else {
				exist.setWatch(false);		
			}
			break;
		case OBSERVE:
			if(!exist.isWatch()) {
				deleteable = true;
			}else {
				exist.setObserve(false);		
			}
			break;
		default:
			LOG.info("Not supported type.");
		}
		
		if(deleteable) {
			delete(exist);
			inMemoryMappingTable.get(endpoint).remove(path);		
		}else {			
			update(exist);		
		}			
	}
	
	public static void addNewDataToMemoryTable(ObservationInfo newInfo) {	
		
		if(!inMemoryMappingTable.containsKey(newInfo.getEndpoint())) {
			inMemoryMappingTable.put(newInfo.getEndpoint(), new HashMap<String, ObservationInfo>());			
		}
		
		inMemoryMappingTable.get(newInfo.getEndpoint()).put(newInfo.getPath(), newInfo);		
	}
	
	private static ObservationInfo findOneFromMemory(String endpoint, String path) {
		Map<String, ObservationInfo> endpointMap = inMemoryMappingTable.get(endpoint);
		
		if(endpointMap == null) {
			return null;
		}	
		
		return endpointMap.get(path);
	}

	public static boolean availableEventToClient(String endpoint, String path) {	
		ObservationInfo exist = findOneFromMemory(endpoint, path);		
		return exist != null && exist.isObserve();
	}
	
}
