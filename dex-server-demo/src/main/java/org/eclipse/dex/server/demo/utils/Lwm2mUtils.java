package org.eclipse.dex.server.demo.utils;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.core.node.LwM2mNode;
import org.eclipse.dex.core.node.LwM2mSingleResource;
import org.eclipse.dex.core.request.ContentFormat;
import org.eclipse.dex.core.request.WriteRequest;
import org.eclipse.dex.core.request.WriteRequest.Mode;
import org.eclipse.dex.core.response.WriteResponse;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.registration.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Lwm2mUtils {

	private static final Logger LOG = LoggerFactory.getLogger(Lwm2mUtils.class);
	
	//라이프 타입 업데이트에 의한 lwm2m 리소스(라이프타임(1/0/1) 에 write 명령 전송)
	public static void write (DexServer server, String deviceId, long lifeTimeSec, String target)
	{		
		Registration registration = server.getRegistrationService().getByEndpoint(deviceId);
		
		if(registration!=null) {		
			try {
				ContentFormat contentFormat = null;
				LwM2mNode node = LwM2mSingleResource.newIntegerResource(1, lifeTimeSec);
				WriteRequest request = new WriteRequest(Mode.REPLACE, contentFormat, target, node);
				WriteResponse cResponse = server.send(registration, request, 3000);
				if (cResponse == null) {
					LOG.error("Lifetime write timeout.");
				} else if (!cResponse.isSuccess()) {
					throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Write lifetime failed.");					
				} 
			}catch(Exception e) {
				throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
			}			
		} else {
			LOG.error("endpoint not found.");
		}		
	}
}
