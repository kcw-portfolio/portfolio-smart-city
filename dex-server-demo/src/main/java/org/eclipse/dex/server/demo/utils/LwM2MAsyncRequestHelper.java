package org.eclipse.dex.server.demo.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.core.ResponseCode;
import org.eclipse.dex.core.model.ResourceModel.Type;
import org.eclipse.dex.core.node.LwM2mPath;
import org.eclipse.dex.core.node.LwM2mResource;
import org.eclipse.dex.core.node.LwM2mSingleResource;
import org.eclipse.dex.core.observation.Observation;
import org.eclipse.dex.core.request.CancelObservationRequest;
import org.eclipse.dex.core.request.DownlinkRequest;
import org.eclipse.dex.core.response.CancelObservationResponse;
import org.eclipse.dex.core.response.ErrorCallback;
import org.eclipse.dex.core.response.ExecuteResponse;
import org.eclipse.dex.core.response.LwM2mResponse;
import org.eclipse.dex.core.response.ObserveResponse;
import org.eclipse.dex.core.response.ReadResponse;
import org.eclipse.dex.core.response.ResponseCallback;
import org.eclipse.dex.core.response.WriteResponse;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.auto.ObservationInfoManager;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.enums.LwM2MRequestType;
import org.eclipse.dex.server.demo.enums.ObservationRemove;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.DeviceService;
import org.eclipse.dex.server.registration.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LwM2MAsyncRequestHelper {

	private static final Logger LOG = LoggerFactory.getLogger(LwM2MAsyncRequestHelper.class);

	DexServer server;
	
	DeviceService deviceService;

	Executor executor;

	public LwM2MAsyncRequestHelper(DexServer server, Executor executor) {
		super();
		this.server = server;
		this.executor = executor;
		this.deviceService = new DeviceService(server);
	}

	public Map<String, Double> sendRequest(Collection<Registration> targets, DownlinkRequest request, boolean async) {

		Map<String, Double> result = new HashMap<String, Double>();
		List<CompletableFuture<Void>> futures = new ArrayList<CompletableFuture<Void>>();

		if (async) {
			for (Registration d : targets) {
				server.send(d, request, new ResponseCallback() {
					@Override
					public void onResponse(LwM2mResponse response) {

					}

				}, new ErrorCallback() {
					@Override
					public void onError(Exception e) {

					}
				});
			}

		} else {
			for (Registration d : targets) {
				futures.add(CompletableFuture.runAsync(() -> {
					LwM2mResponse resp = null;
				
					try {
						resp = server.send(d, request, 2000);
					} catch (Exception e) {
						LOG.error("Send lwm2m request failed : {}", e.getMessage());						
					}		
					
					if (resp != null && resp.getCode().getCode() >= ResponseCode.CREATED.getCode()
							&& resp.getCode().getCode() <= ResponseCode.CONTENT.getCode()) {
						LwM2mResource rs = null;
						
						if(resp instanceof ObserveResponse) {
							rs = ((LwM2mResource) ((ObserveResponse)resp).getContent());
						}else if(resp instanceof ReadResponse) {
							rs = ((LwM2mResource) ((ReadResponse)resp).getContent());
						}
						
						result.put(d.getEndpoint() + "/" + request.getPath(), (Double)rs.getValue());						
					}

				}, executor));
			}

			CompletableFuture.allOf(futures.toArray(new CompletableFuture[futures.size()])).join();		
		}

		return result;
	}
	
	public Map<String, Map<String, Object>> sendAllRequest(List<RequestTask> tasks) throws GwanakException {

		Map<String, Map<String, Object>> result = new HashMap<>();
		
		final String KEY = "dataset";
		
		result.put(KEY, new HashMap<String, Object>());

		List<CompletableFuture<Void>> futures = new ArrayList<CompletableFuture<Void>>();

		for(RequestTask task : tasks) {
			futures.add(CompletableFuture.runAsync(() -> {
				LwM2mResponse resp = null;
			
				try {
					resp = server.send(task.getRegistration(), task.getConvertedRequest(), 2000);
				} catch (Exception e) {
					LOG.error("RequestTask processing failure : {}", e.getMessage());					
				}		
				
				if (resp != null && resp.isSuccess()) {
					LwM2mResource rs = null;
					
					if(resp instanceof ObserveResponse) {
						rs = ((LwM2mResource) ((ObserveResponse)resp).getContent());
					}else if(resp instanceof ReadResponse) {
						rs = ((LwM2mResource) ((ReadResponse)resp).getContent());
					}else if(resp instanceof CancelObservationResponse) {
						rs = ((LwM2mResource) ((CancelObservationResponse)resp).getContent());
					}else if(resp instanceof WriteResponse) {
						rs = LwM2mSingleResource.newResource(0, resp.isSuccess(), Type.BOOLEAN);	
					}else if(resp instanceof ExecuteResponse) {
						rs = LwM2mSingleResource.newResource(0, resp.isSuccess(), Type.BOOLEAN);						
					}						
		
					result.get(KEY).put(task.getRegistration().getEndpoint() + "/" + task.getPath(), rs.getValue());						
				}

			}, executor));				
		}		

		CompletableFuture.allOf(futures.toArray(new CompletableFuture[futures.size()])).join();			

		return result;
	}
	
	public List<RequestTask> createTaskFromDataSet(List<String> dataSet, LwM2MRequestType requestType) throws GwanakException {
		
		List<RequestTask> tasks = new ArrayList<RequestTask>();
		
		Set<String> endpoints = dataSet.stream().map(x -> x.split("/")[0]).collect(Collectors.toSet());
		
		List<Device> targets = (List<Device>) deviceService.findAllByIdIn(endpoints).getData();
		
		if(endpoints.size() != targets.size()) {
			throw new GwanakException(Status.BAD_REQUEST, "Endpoint not exist. [ " + endpoints.size() + " != " + targets.size() + "]");
		}
		
		Map<String, Registration> clientMap = targets.stream().collect(Collectors.toMap(z -> z.getId(), y -> y.getRegistration()));			
		
		for(String s : dataSet) {
			String[] spliteddataSet = s.split("/", 2);		
			
			if(requestType == LwM2MRequestType.OBSERVE_CANCEL) {
				Observation observation = null;
				LwM2mPath lwPath = new LwM2mPath(spliteddataSet[1]);

				for (Observation obs : server.getObservationService().getObservations(clientMap.get(spliteddataSet[0]))) {
					if (lwPath.equals(obs.getPath())) {
						observation = obs;
					}
				}
				
				if(observation != null) {
					tasks.add(new RequestTask(clientMap.get(spliteddataSet[0]), spliteddataSet[1], observation, requestType));		
				}
			}else {
				tasks.add(new RequestTask(clientMap.get(spliteddataSet[0]), spliteddataSet[1], requestType));					
			}			
		}		
		
		return tasks;		
	}	

}
