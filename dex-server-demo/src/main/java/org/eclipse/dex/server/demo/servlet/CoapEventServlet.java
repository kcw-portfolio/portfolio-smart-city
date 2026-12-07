/*******************************************************************************
 * Copyright (c) 2013-2015 Sierra Wireless and others.
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * and Eclipse Distribution License v1.0 which accompany this distribution.
 * 
 * The Eclipse Public License is available at
 *    http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *    http://www.eclipse.org/org/documents/edl-v10.html.
 * 
 * Contributors:
 *     Sierra Wireless - initial API and implementation
 *******************************************************************************/
package org.eclipse.dex.server.demo.servlet;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.http.HttpServletRequest;

import org.eclipse.californium.core.network.Endpoint;
import org.eclipse.dex.core.node.LwM2mNode;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.servlet.json.LwM2mNodeSerializer;
import org.eclipse.dex.server.demo.servlet.json.RegistrationSerializer;
import org.eclipse.dex.server.demo.servlet.log.CoapMessage;
import org.eclipse.dex.server.demo.servlet.log.CoapMessageListener;
import org.eclipse.dex.server.demo.servlet.log.CoapMessageTracer;
import org.eclipse.dex.server.registration.Registration;
import org.eclipse.dex.server.registration.RegistrationUpdate;
import org.eclipse.jetty.servlets.EventSource;
import org.eclipse.jetty.servlets.EventSourceServlet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;

public class CoapEventServlet extends EventSourceServlet {

    private static final String EVENT_COAP_LOG = "COAPLOG";
    
    private static final String QUERY_PARAM_ENDPOINT = "ep";	

    private static final long serialVersionUID = 1L;

    private static final Logger LOG = LoggerFactory.getLogger(CoapEventServlet.class);

    private final Gson gson;

    private final CoapMessageTracer coapMessageTracer;

    private Set<GwanakEventSource> eventSources = Collections
            .newSetFromMap(new ConcurrentHashMap<GwanakEventSource, Boolean>());    
    

    public CoapEventServlet(DexServer server, int securePort) {

        // add an interceptor to each endpoint to trace all CoAP messages
        coapMessageTracer = new CoapMessageTracer(server.getRegistrationService());
        for (Endpoint endpoint : server.coap().getServer().getEndpoints()) {
            endpoint.addInterceptor(coapMessageTracer);
        }

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(Registration.class,
                new RegistrationSerializer(server.getPresenceService()));
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mNode.class, new LwM2mNodeSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }

    private synchronized void sendEvent(String event, String data, String endpoint) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Dispatching {} event from endpoint {}", event, endpoint);
        }

        for (GwanakEventSource eventSource : eventSources) {
            if (eventSource.getEndpoint() == null || eventSource.getEndpoint().equals(endpoint)) {
                eventSource.sentEvent(event, data);
            }
        }
    }

    class ClientCoapListener implements CoapMessageListener {

        private final String endpoint;

        ClientCoapListener(String endpoint) {
            this.endpoint = endpoint;
        }

        @Override
        public void trace(CoapMessage message) {
            JsonElement coapLog = CoapEventServlet.this.gson.toJsonTree(message);
            coapLog.getAsJsonObject().addProperty("ep", this.endpoint);
            String coapLogWithEndPoint = CoapEventServlet.this.gson.toJson(coapLog);
            sendEvent(EVENT_COAP_LOG, coapLogWithEndPoint, endpoint);
        }

    }

    private void cleanCoapListener(String endpoint) {
        // remove the listener if there is no more eventSources for this endpoint
        for (GwanakEventSource eventSource : eventSources) {
            if (eventSource.getEndpoint() == null || eventSource.getEndpoint().equals(endpoint)) {
                return;
            }
        }
        coapMessageTracer.removeListener(endpoint);
    }

    @Override
    protected EventSource newEventSource(HttpServletRequest req) {
        String endpoint = req.getParameter(QUERY_PARAM_ENDPOINT);
        return new GwanakEventSource(endpoint);
    }

    private class GwanakEventSource implements EventSource {

        private String endpoint;
        private Emitter emitter;        
       
        public GwanakEventSource(String endpoint) {
            this.endpoint = endpoint;
        }        

        @Override
        public void onOpen(Emitter emitter) throws IOException {
            this.emitter = emitter;
            eventSources.add(this);
            if (endpoint != null) {
                coapMessageTracer.addListener(endpoint, new ClientCoapListener(endpoint));
            }
        }

        @Override
        public void onClose() {
            cleanCoapListener(endpoint);
            eventSources.remove(this);
        }

        public void sentEvent(String event, String data) {
            try {
                emitter.event(event, data);
            } catch (IOException e) {
//                e.printStackTrace();
                onClose();
            }
        }

        public String getEndpoint() {
            return endpoint;
        }        
        
    }

    @SuppressWarnings("unused")
    private class RegUpdate {
        public Registration registration;
        public RegistrationUpdate update;
    }
}
