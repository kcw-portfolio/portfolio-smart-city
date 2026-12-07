package org.eclipse.dex.server.demo.utils;

import org.eclipse.dex.core.observation.Observation;
import org.eclipse.dex.core.request.CancelObservationRequest;
import org.eclipse.dex.core.request.DownlinkRequest;
import org.eclipse.dex.core.request.ObserveRequest;
import org.eclipse.dex.core.request.ReadRequest;
import org.eclipse.dex.server.demo.enums.LwM2MRequestType;
import org.eclipse.dex.server.registration.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestTask {
	
	private static final Logger LOG = LoggerFactory.getLogger(RequestTask.class);
	
	private Registration registration;
	private String path;
	private Observation observation;
	private LwM2MRequestType requestType;

	public RequestTask(Registration registration, String path, LwM2MRequestType requestType) {
		this.registration = registration;
		this.path = path;
		this.requestType = requestType;
	}
	
	public RequestTask(Registration registration, String path, Observation observation, LwM2MRequestType requestType) {
		this.registration = registration;
		this.path = path;
		this.observation = observation;
		this.requestType = requestType;
	}

	public Registration getRegistration() {
		return registration;
	}

	public String getPath() {
		return path;
	}

	public LwM2MRequestType getRequestType() {
		return requestType;
	}
	
	public DownlinkRequest getConvertedRequest() {
		
		DownlinkRequest created = null;
		
		switch(requestType) {
		case OBSERVE:
			created = new ObserveRequest(path);
			break;
		case OBSERVE_CANCEL:
			created = new CancelObservationRequest(observation);
			break;
		case READ:
			created = new ReadRequest(path);
			break;
		default:
			LOG.error("Not supported rquest type.");
		}
		
		return created;
	}

}