package org.eclipse.dex.server.demo.db;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang.StringUtils;
import org.eclipse.dex.core.node.LwM2mMultipleResource;
import org.eclipse.dex.core.node.LwM2mNode;
import org.eclipse.dex.core.node.LwM2mObjectInstance;
import org.eclipse.dex.core.node.LwM2mPath;
import org.eclipse.dex.core.node.LwM2mResource;
import org.eclipse.dex.core.node.LwM2mSingleResource;
import org.eclipse.dex.core.request.ContentFormat;
import org.eclipse.dex.core.request.ReadRequest;
import org.eclipse.dex.core.request.WriteRequest;
import org.eclipse.dex.core.request.WriteRequest.Mode;
import org.eclipse.dex.core.response.ErrorCallback;
import org.eclipse.dex.core.response.ReadResponse;
import org.eclipse.dex.core.response.ResponseCallback;
import org.eclipse.dex.core.response.WriteResponse;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.DeviceExtendValue;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.registration.Registration;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeviceUpdater {

    private static final Logger LOG = LoggerFactory.getLogger(DeviceUpdater.class);

	public static final ExecutorService threadPool = Executors.newFixedThreadPool(10);
    private static DexServer server;
    
    private boolean locationUpdate = false;

	public DeviceUpdater() {
	}
	
	public DeviceUpdater(boolean locationUpdate) {
		this.locationUpdate = locationUpdate;
	}
	
	public DeviceUpdater(DexServer lwServer) {
		server = lwServer;
	}
	
	public void updateDeviceInfo(final Registration registration, final Device device) {
		// Update Device's Location-Info(latitude, longitude) from client(endpoint).
    	
		if(server == null){			
			LOG.error("updateDeviceInfo failed. server is null.");		
			return;
		}		
		
		threadPool.execute(new Runnable() {
			
			@Override
			public void run() {						
				for (int i = 0; i < 3; i++) {
					try {
						//2018.10.02 - ContentFormat				
						ReadRequest request = null;
						
						//locationUpdate 이면 location 정보 업데이트 않함
						String path ="";
						switch (i) {
						case 0:
							path ="/3/0";
							break;
						case 1:
							path ="/6/0";
							break;					
						case 2:
							path ="/4/0";
							break;
				
						default:
							break;
						}
						
						request = new ReadRequest(ContentFormat.TLV, path);						
						sendReadRequestAsync(registration, request, device);										
						
					}catch(Exception e) {
						LOG.error(e.getMessage());
					}								                
				} 				
			}		
		});
	}
	
	public void setLwServer(DexServer lwServer) {
		this.server = lwServer;		
	}
	
	private void sendReadRequestAsync(final Registration registration, final ReadRequest readRequest, final Device device) {
		if (registration != null) {
			
			int objectId = readRequest.getPath().getObjectId();
			String path = readRequest.getPath().toString();
			
			server.send(registration, readRequest, 1500, new ResponseCallback<ReadResponse>() {						
			    @Override
			    public void onResponse(ReadResponse response) {
			    	if(response.isFailure()){			    		
						LOG.debug("Request failure : {}", response.getCode());						
					}else{
						LwM2mNode content = response.getContent();
						
						if(content instanceof LwM2mObjectInstance){			
							
							List<DeviceExtendValue> extendValues = new ArrayList<DeviceExtendValue>();			
							
							LwM2mObjectInstance instance = (LwM2mObjectInstance) content;
							Map<Integer, LwM2mResource> resources = instance.getResources();							
							
							switch (objectId) {
							case 3:
								
								LwM2mResource manufacturerRes = resources.get(0);
								LwM2mResource modelNumberRes = resources.get(1);
								LwM2mResource serialNumberRes = resources.get(2);
								LwM2mResource firmwareVersionRes = resources.get(3);
								
								if(manufacturerRes != null){		
									extendValues.add(new DeviceExtendValue(new Device(registration.getEndpoint()), path + "/0", String.valueOf(manufacturerRes.getValue()), manufacturerRes.getType()));										
								}									
								
								if(modelNumberRes != null){										
									extendValues.add(new DeviceExtendValue(new Device(registration.getEndpoint()), path + "/1", String.valueOf(modelNumberRes.getValue()), modelNumberRes.getType()));
								}
								
								if(serialNumberRes != null){								
									extendValues.add(new DeviceExtendValue(new Device(registration.getEndpoint()), path + "/2", String.valueOf(serialNumberRes.getValue()), serialNumberRes.getType()));										
								}
								
								if(firmwareVersionRes != null){									
									extendValues.add(new DeviceExtendValue(new Device(registration.getEndpoint()), path + "/3", String.valueOf(firmwareVersionRes.getValue()), firmwareVersionRes.getType()));
								}
									
								break;

							case 6:
								
								if(!locationUpdate) break;												
								
								LwM2mResource latResource = resources.get(0);
								LwM2mResource longResource = resources.get(1);									
								
								if(latResource != null){		 					
									extendValues.add(new DeviceExtendValue(new Device(registration.getEndpoint()), path + "/0", String.valueOf(latResource.getValue()), latResource.getType()));										
								}
								
								if(longResource != null){		
									extendValues.add(new DeviceExtendValue(new Device(registration.getEndpoint()), path + "/1", String.valueOf(longResource.getValue()), latResource.getType()));
								}
								
								break;									
							
							case 4:
								LwM2mResource ipAddress = resources.get(4);
					
								String finalAddress = null;
				
								if(ipAddress != null && ipAddress.isMultiInstances()){	
									if(((LwM2mMultipleResource)ipAddress).getValues().size() != 0) {
										finalAddress = (String)(ipAddress.getValue(0));	
										
										for(Map.Entry<Integer, ?> node : ((LwM2mMultipleResource)ipAddress).getValues().entrySet()) {
											try {	
												InetAddress address = InetAddress.getByName(node.getValue().toString());
												if(address instanceof Inet4Address && !(address.isSiteLocalAddress())) {														
													finalAddress = (String)(node.getValue());	
													break;
												}
											} catch (UnknownHostException e) {											
												e.printStackTrace();
											}
										}
									}	
									
									if(finalAddress != null) {
										extendValues.add(new DeviceExtendValue(new Device(registration.getEndpoint()), path + "/4", finalAddress, ipAddress.getType()));
									}								
								}
								break;													
							default:
								break;							
							}		
							
							updateToDB(device, extendValues);
						}					
					}
			    };
			}, new ErrorCallback() {				
			    @Override
			    public void onError(Exception e) {			    	
			    	LOG.info("ReadRequest failed : {}", e.getMessage());
			    }
			});               	
        } 
	}	
	
	private void updateToDB(final Device device, List<DeviceExtendValue> extendValues) {
		
		Session session = HibernateUtil.getSession();
 		session.beginTransaction();		 		
 		
 		try {	
 			
 			List<String> values = extendValues.stream().map(x -> x.getLwM2mPath()).collect(Collectors.toList());
 			List<DeviceExtendValue> fromDB;
 			Map<String, Long> exists;
 			
 			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<DeviceExtendValue> query = builder.createQuery(DeviceExtendValue.class);
			Root<DeviceExtendValue> root = query.from(DeviceExtendValue.class);

			List<Predicate> predicates = new ArrayList<Predicate>();
			
			predicates.add(builder.equal(root.get("endpoint").get("seq"), device.getSeq()));
			predicates.add(builder.in(root.get("lwM2mPath")).value(values));
			
			query.select(root).where(builder.and( predicates.toArray(new Predicate[] {})));
 		
			Query<DeviceExtendValue> q = session.createQuery(query);
			fromDB = q.getResultList();
					
			exists = fromDB.stream().collect(Collectors.toMap(DeviceExtendValue::getLwM2mPath, DeviceExtendValue::getSeq));				
			
 			if(device != null) {		 			
 				session.clear();
 				
 				for(DeviceExtendValue v : extendValues) {	 					
 					v.setSeq(exists.get(v.getLwM2mPath()));		 
 					v.setEndpoint(device);
 					session.saveOrUpdate(v);
 				}
 				
 				session.getTransaction().commit();	 				
 			}
 			
 		} catch (Exception e) {
 			session.getTransaction().rollback();
            LOG.error("updateToDB failed.", e);
 			e.printStackTrace();
 		} finally {
 			session.close();
 		}
	}
}
