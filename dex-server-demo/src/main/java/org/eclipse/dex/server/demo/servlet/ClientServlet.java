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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.eclipse.dex.core.ResponseCode;
import org.eclipse.dex.core.attributes.AttributeSet;
import org.eclipse.dex.core.model.LwM2mModel;
import org.eclipse.dex.core.model.ObjectLoader;
import org.eclipse.dex.core.model.ResourceModel;
import org.eclipse.dex.core.model.StaticModel;
import org.eclipse.dex.core.model.ResourceModel.Type;
import org.eclipse.dex.core.node.LwM2mNode;
import org.eclipse.dex.core.node.LwM2mObjectInstance;
import org.eclipse.dex.core.node.LwM2mPath;
import org.eclipse.dex.core.node.LwM2mSingleResource;
import org.eclipse.dex.core.node.codec.CodecException;
import org.eclipse.dex.core.observation.Observation;
import org.eclipse.dex.core.request.BindingMode;
import org.eclipse.dex.core.request.CancelObservationRequest;
import org.eclipse.dex.core.request.ContentFormat;
import org.eclipse.dex.core.request.CreateRequest;
import org.eclipse.dex.core.request.DeleteRequest;
import org.eclipse.dex.core.request.DiscoverRequest;
import org.eclipse.dex.core.request.ExecuteRequest;
import org.eclipse.dex.core.request.ObserveRequest;
import org.eclipse.dex.core.request.ReadRequest;
import org.eclipse.dex.core.request.WriteAttributesRequest;
import org.eclipse.dex.core.request.WriteRequest;
import org.eclipse.dex.core.request.WriteRequest.Mode;
import org.eclipse.dex.core.request.exception.ClientSleepingException;
import org.eclipse.dex.core.request.exception.InvalidRequestException;
import org.eclipse.dex.core.request.exception.InvalidResponseException;
import org.eclipse.dex.core.request.exception.RequestCanceledException;
import org.eclipse.dex.core.request.exception.RequestRejectedException;
import org.eclipse.dex.core.response.CancelObservationResponse;
import org.eclipse.dex.core.response.CreateResponse;
import org.eclipse.dex.core.response.DeleteResponse;
import org.eclipse.dex.core.response.DiscoverResponse;
import org.eclipse.dex.core.response.ExecuteResponse;
import org.eclipse.dex.core.response.LwM2mResponse;
import org.eclipse.dex.core.response.ObserveResponse;
import org.eclipse.dex.core.response.ReadResponse;
import org.eclipse.dex.core.response.WriteAttributesResponse;
import org.eclipse.dex.core.response.WriteResponse;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.auto.DataRecorder;
import org.eclipse.dex.server.demo.auto.ObservationInfoManager;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.enums.ObservationRemove;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.servlet.json.LwM2mNodeDeserializer;
import org.eclipse.dex.server.demo.servlet.json.LwM2mNodeSerializer;
import org.eclipse.dex.server.demo.servlet.json.RegistrationSerializer;
import org.eclipse.dex.server.demo.servlet.json.ResponseSerializer;
import org.eclipse.dex.server.demo.utils.LwM2MAuthHelper;
import org.eclipse.dex.server.demo.utils.MagicLwM2mValueConverter;
import org.eclipse.dex.server.registration.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

/**
 * Service HTTP REST API calls.
 */
public class ClientServlet extends HttpServlet {

    private static final String FORMAT_PARAM = "format";
    private static final String TIMEOUT_PARAM = "timeout";
    private static final String REPLACE_PARAM = "replace";
    
    private static final String COMMAND_PARAM = "command";
    private static final String WRITE_ATTRIBUTES_VALUE = "writeAttributes";
    private static final String CANCEL_PARAMETER_VALUE = "cancelParameter";

    private static final Logger LOG = LoggerFactory.getLogger(ClientServlet.class);

    private static final long DEFAULT_TIMEOUT = 5000; // ms
    
    private static final long TIMEOUT_FIRMWARE_UPDATE = 15 * 60 * 1000; // 15 min

    private static final long serialVersionUID = 1L;

    private final DexServer server;

    private final Gson gson;

    private final LwM2mModel model;

    private final MagicLwM2mValueConverter converter;
    
    private ObservationInfoManager observationInfoManager;
    
    private LwM2MAuthHelper lwm2mAuthHelper = new LwM2MAuthHelper();
    
    private List<DataRecorder> recorders = new ArrayList<>();

    public ClientServlet(DexServer server) {
        this.server = server;

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(Registration.class,
                new RegistrationSerializer(server.getPresenceService()));
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mResponse.class, new ResponseSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mNode.class, new LwM2mNodeSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mNode.class, new LwM2mNodeDeserializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
        this.model = new StaticModel(ObjectLoader.loadDefault());
        this.converter = new MagicLwM2mValueConverter();
    }
    
    public ClientServlet(DexServer server, ObservationInfoManager observationInfoManager) {
        this(server);
        this.observationInfoManager = observationInfoManager;    
    }
    
    public ClientServlet(DexServer server, ObservationInfoManager observationInfoManager, DataRecorder dataRecorder) {
        this(server, observationInfoManager);
        this.recorders.add(dataRecorder);
    }
    
    @Override
	protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {	
		
		if("dev".equals(AppConfig.getProperties().getProperty("devMode").toString()) || lwm2mAuthHelper.isAllowedAccess(req)) {
			LOG.info("LwM2M Allowed.");
			super.service(req, resp);		
		}else {
			LOG.info("LwM2M Access Not Allowed.");
			resp.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);				
		}		
	}

    /**
     * {@inheritDoc}
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        // all registered clients
        if (req.getPathInfo() == null) {
            Collection<Registration> registrations = new ArrayList<>();
            for (Iterator<Registration> iterator = server.getRegistrationService().getAllRegistrations(); iterator
                    .hasNext();) {
                registrations.add(iterator.next());
            }

            String json = this.gson.toJson(registrations.toArray(new Registration[] {}));
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes(StandardCharsets.UTF_8));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        String[] path = StringUtils.split(req.getPathInfo(), '/');
        if (path.length < 1) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
            return;
        }
        String clientEndpoint = path[0];

        // /endPoint : get client
        if (path.length == 1) {
            Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
            if (registration != null) {
                resp.setContentType("application/json");
                resp.getOutputStream().write(this.gson.toJson(registration).getBytes(StandardCharsets.UTF_8));
                resp.setStatus(HttpServletResponse.SC_OK);
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format("no registered client with id '%s'", clientEndpoint).flush();
            }
            return;
        }

        // /clients/endPoint/LWRequest/discover : do LightWeight M2M discover request on a given client.
        if (path.length >= 3 && "discover".equals(path[path.length - 1])) {
            String target = StringUtils.substringBetween(req.getPathInfo(), clientEndpoint, "/discover");
            try {
                Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
                if (registration != null) {
                    // create & process request
                    DiscoverRequest request = new DiscoverRequest(target);
                    DiscoverResponse cResponse = server.send(registration, request, extractTimeout(req));
                    processDeviceResponse(req, resp, cResponse);
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().format("No registered client with id '%s'", clientEndpoint).flush();
                }
            } catch (RuntimeException | InterruptedException e) {
                handleException(e, resp);
            }
            return;
        }
        
        /**
         *     Observation Cancel
         *     /{endpoint}/{objectId}/{objectInstanceId}/{resourceId}?command=cancelParameter                  
          **/
        
        if (req.getParameter(COMMAND_PARAM) != null && CANCEL_PARAMETER_VALUE.equals(req.getParameter(COMMAND_PARAM))) {
            
            try {                
                LOG.info("observe cancel.......................");
                String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
                Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);              
              
                if (registration != null && target != null) {
                    
                    LOG.info("observe cancel client is not null ");                                        
                                  
                    Observation observation = null;
                    LwM2mPath lwPath = new LwM2mPath(target);

                    for (Observation obs : server.getObservationService().getObservations(registration)) {
                        
                        if (lwPath.equals(obs.getPath())) {
                          observation = obs;
                        }
                    }
                    
                    if (observation != null) {                        
                        CancelObservationRequest request = new CancelObservationRequest(observation);
                        CancelObservationResponse response = server.send(registration, request, DEFAULT_TIMEOUT);                                       

                        // db Observation delete                        
                        try {                                
                            ObservationInfoManager.remove(clientEndpoint, target, ObservationRemove.OBSERVE);
                        } catch (GwanakException e) {                                        
                            e.printStackTrace();
                        }                                  
                        
                        resp.setStatus(HttpServletResponse.SC_OK);
                    } else {
                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        resp.getWriter().format("no registered observation with path '%s'", target).flush();
                    }        

                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().format("no registered client with id '%s'", clientEndpoint).flush();
                }
            } catch (IllegalArgumentException e) {
                LOG.warn("Invalid request", e);
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().append(e.getMessage()).flush();
            } catch (InterruptedException e) {
                LOG.warn("Thread Interrupted", e);
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().append(e.getMessage()).flush();
            }
            return;
        }    

        // /clients/endPoint/LWRequest : do LightWeight M2M read request on a given client.
        try {
            String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
            if (registration != null) {
                // get content format
                String contentFormatParam = req.getParameter(FORMAT_PARAM);
                ContentFormat contentFormat = contentFormatParam != null
                        ? ContentFormat.fromName(contentFormatParam.toUpperCase())
                        : null;

                // create & process request
                ReadRequest request = new ReadRequest(contentFormat, target);
                ReadResponse cResponse = server.send(registration, request, extractTimeout(req));
                processDeviceResponse(req, resp, cResponse);
                
                if(cResponse != null && cResponse.isSuccess()) {
                	for(DataRecorder d : recorders) {
                		d.saveToCurrentDB(registration, request.getPath(), cResponse);
                	}
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format("No registered client with id '%s'", clientEndpoint).flush();
            }
        } catch (RuntimeException | InterruptedException e) {
            handleException(e, resp);
        }
    }

    private void handleException(Exception e, HttpServletResponse resp) throws IOException {
        if (e instanceof InvalidRequestException || e instanceof CodecException
                || e instanceof ClientSleepingException) {
            LOG.warn("Invalid request", e);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().append("Invalid request:").append(e.getMessage()).flush();
        } else if (e instanceof RequestRejectedException) {
            LOG.warn("Request rejected", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append("Request rejected:").append(e.getMessage()).flush();
        } else if (e instanceof RequestCanceledException) {
            LOG.warn("Request cancelled", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append("Request cancelled:").append(e.getMessage()).flush();
        } else if (e instanceof InvalidResponseException) {
            LOG.warn("Invalid response", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append("Invalid Response:").append(e.getMessage()).flush();
        } else if (e instanceof InterruptedException) {
            LOG.warn("Thread Interrupted", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append("Thread Interrupted:").append(e.getMessage()).flush();
        } else {
            LOG.warn("Unexpected exception", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append("Unexpected exception:").append(e.getMessage()).flush();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];

        // at least /endpoint/objectId/instanceId
        if (path.length < 3) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
            return;
        }
        
        /**    
         * EX. http://127.0.0.1:8080/api/clients/client_name/6/0/0/attributes?pmin=30&pmax=120 
         */        

        try {
            String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
            if (registration != null) {
                if(WRITE_ATTRIBUTES_VALUE.equals(req.getParameter(COMMAND_PARAM))) {
                    /* old web support */
                    
                    String validQueryString = StringUtils.strip(req.getQueryString().toLowerCase().replaceAll("command=writeattributes", ""), "&");
                    AttributeSet attributes = AttributeSet.parse(validQueryString);
                    
                    WriteAttributesRequest request = new WriteAttributesRequest(target, attributes);
                    WriteAttributesResponse cResponse = server.send(registration, request, extractTimeout(req));
                    processDeviceResponse(req, resp, cResponse);                    
                 
                } else if (path.length >= 3 && "attributes".equals(path[path.length - 1])) {                
                    // create & process request WriteAttributes request
                    target = StringUtils.removeEnd(target, path[path.length - 1]);
                    AttributeSet attributes = AttributeSet.parse(req.getQueryString());
                    WriteAttributesRequest request = new WriteAttributesRequest(target, attributes);
                    WriteAttributesResponse cResponse = server.send(registration, request, extractTimeout(req));
                    processDeviceResponse(req, resp, cResponse);
                } else {
                    // get content format
                    String contentFormatParam = req.getParameter(FORMAT_PARAM);
                    ContentFormat contentFormat = contentFormatParam != null
                            ? ContentFormat.fromName(contentFormatParam.toUpperCase())
                            : null;

                    // get replace parameter
                    String replaceParam = req.getParameter(REPLACE_PARAM);
                    boolean replace = true;
                    if (replaceParam != null)
                        replace = Boolean.valueOf(replaceParam);

                    // create & process request
                    LwM2mNode node = extractLwM2mNode(target, req, new LwM2mPath(target));
                    WriteRequest request = new WriteRequest(replace ? Mode.REPLACE : Mode.UPDATE, contentFormat, target,
                            node);
                    WriteResponse cResponse = server.send(registration, request, extractTimeout(req));
                    processDeviceResponse(req, resp, cResponse);
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format("No registered client with id '%s'", clientEndpoint).flush();
            }
        } catch (RuntimeException | InterruptedException e) {
            handleException(e, resp);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];

        // /clients/endPoint/LWRequest/observe : do LightWeight M2M observe request on a given client.
        if (path.length >= 3 && "observe".equals(path[path.length - 1])) {
            try {
                String target = StringUtils.substringBetween(req.getPathInfo(), clientEndpoint, "/observe");
                Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
                if (registration != null) {
                    // get content format
                    String contentFormatParam = req.getParameter(FORMAT_PARAM);
                    ContentFormat contentFormat = contentFormatParam != null
                            ? ContentFormat.fromName(contentFormatParam.toUpperCase())
                            : null;

                    // create & process request
                    ObserveRequest request = new ObserveRequest(contentFormat, target);
                    ObserveResponse cResponse = server.send(registration, request, extractTimeout(req));
                    processDeviceResponse(req, resp, cResponse);
                    
                    if (cResponse.getCode() == ResponseCode.CONTENT) {                                            
                        ObservationInfoManager.saveOrUpdate(clientEndpoint, target, true, null);                        
                    }
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().format("no registered client with id '%s'", clientEndpoint).flush();
                }
            } catch (RuntimeException | InterruptedException e) {
                handleException(e, resp);
            }
            return;
        }

        String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);

        // /clients/endPoint/LWRequest : do LightWeight M2M execute request on a given client.
        if (path.length == 4) {
            try {
                Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
                if (registration != null) {
                    String params = null;
                    
                    if (target.contains("/5/0/0")) {                    
                        processFirmwareUpload(registration, target, req, resp);
                    }else {
                        
                    	if (req.getContentLength() > 0) {
                            params = IOUtils.toString(req.getInputStream(), StandardCharsets.UTF_8);
                        }
                        ExecuteRequest request = new ExecuteRequest(target, params);
                        ExecuteResponse cResponse = server.send(registration, request, extractTimeout(req));
                        processDeviceResponse(req, resp, cResponse);
                        
                    }                             
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().format("no registered client with id '%s'", clientEndpoint).flush();
                }
            } catch (RuntimeException | InterruptedException e) {
                handleException(e, resp);
            }
            return;
        }

        // /clients/endPoint/LWRequest : do LightWeight M2M create request on a given client.
        if (2 <= path.length && path.length <= 3) {
            try {
                Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
                if (registration != null) {
                    // get content format
                    String contentFormatParam = req.getParameter(FORMAT_PARAM);
                    ContentFormat contentFormat = contentFormatParam != null
                            ? ContentFormat.fromName(contentFormatParam.toUpperCase())
                            : null;

                    // create & process request
                    LwM2mNode node = extractLwM2mNode(target, req, new LwM2mPath(target));
                    if (node instanceof LwM2mObjectInstance) {
                        CreateRequest request;
                        if (node.getId() == LwM2mObjectInstance.UNDEFINED) {
                            request = new CreateRequest(contentFormat, target,
                                    ((LwM2mObjectInstance) node).getResources().values());
                        } else {
                            request = new CreateRequest(contentFormat, target, (LwM2mObjectInstance) node);
                        }

                        CreateResponse cResponse = server.send(registration, request, extractTimeout(req));
                        processDeviceResponse(req, resp, cResponse);
                    } else {
                        throw new IllegalArgumentException("payload must contain an object instance");
                    }
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().format("no registered client with id '%s'", clientEndpoint).flush();
                }
            } catch (RuntimeException | InterruptedException e) {
                handleException(e, resp);
            }
            return;
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];

        // /clients/endPoint/LWRequest/observe : cancel observation for the given resource.
        if (path.length >= 3 && "observe".equals(path[path.length - 1])) {
            try {
                String target = StringUtils.substringsBetween(req.getPathInfo(), clientEndpoint, "/observe")[0];
                Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
                if (registration != null) {       
                	if(BindingMode.T == registration.getBindingMode()) {
                        Set<Observation> observations = server.getObservationService().getObservations(registration);
                        LwM2mPath lwPath = new LwM2mPath(target);                     
                        
                        for (Observation observation : observations) {
                            if (lwPath.equals(observation.getPath())) {
                                try {
                                    CancelObservationRequest cancelRequest = new CancelObservationRequest(observation);
                                    CancelObservationResponse cancelResponse = server.send(registration, cancelRequest, DEFAULT_TIMEOUT);
                                    
                                    if(cancelResponse != null && (cancelResponse.getCode() == ResponseCode.CONTENT
                                    		|| cancelResponse.getCode() == ResponseCode.CHANGED)) {                                    	
                                    
                                    }
                                } catch (RequestCanceledException | InterruptedException e) {
                                    LOG.warn("Observe {} proactive canceled at {}: {}", target,
                                            registration.getEndpoint(), e);
                                }
                            }
                        }    
                    }
                	
                	if(server.getObservationService().cancelObservations(registration, target) >= 1) {               		
                        try {
                            ObservationInfoManager.remove(clientEndpoint, target, ObservationRemove.OBSERVE);
                        } catch (GwanakException e) {                        
                            e.printStackTrace();
                        }
                	}               	
                	resp.setStatus(HttpServletResponse.SC_OK);                     
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().format("no registered client with id '%s'", clientEndpoint).flush();
                }
            } catch (RuntimeException e) {
                handleException(e, resp);
            }
            return;
        }

        // /clients/endPoint/LWRequest/ : delete instance
        try {
            String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            Registration registration = server.getRegistrationService().getByEndpoint(clientEndpoint);
            if (registration != null) {
                DeleteRequest request = new DeleteRequest(target);
                DeleteResponse cResponse = server.send(registration, request, extractTimeout(req));
                processDeviceResponse(req, resp, cResponse);
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format("no registered client with id '%s'", clientEndpoint).flush();
            }
        } catch (RuntimeException | InterruptedException e) {
            handleException(e, resp);
        }
    }

    private void processDeviceResponse(HttpServletRequest req, HttpServletResponse resp, LwM2mResponse cResponse)
            throws IOException {
        if (cResponse == null) {
            LOG.warn(String.format("Request %s%s timed out.", req.getServletPath(), req.getPathInfo()));
            resp.setStatus(HttpServletResponse.SC_GATEWAY_TIMEOUT);
            resp.getWriter().append("Request timeout").flush();
        } else {
            String response = this.gson.toJson(cResponse);
            resp.setContentType("application/json");
            resp.getOutputStream().write(response.getBytes());
            resp.setStatus(HttpServletResponse.SC_OK);
        }
    }

    private LwM2mNode extractLwM2mNode(String target, HttpServletRequest req, LwM2mPath path) throws IOException {
        String contentType = StringUtils.substringBefore(req.getContentType(), ";");
        if ("application/json".equals(contentType)) {
            String content = IOUtils.toString(req.getInputStream(), req.getCharacterEncoding());
            LwM2mNode node;
            try {
                node = gson.fromJson(content, LwM2mNode.class);
                if (node instanceof LwM2mSingleResource) {
                    // TODO HACK resource type should be extracted from json value but this is not yet available.
                    LwM2mSingleResource singleResource = (LwM2mSingleResource) node;
                    ResourceModel resourceModel = model.getResourceModel(path.getObjectId(), singleResource.getId());
                    if (resourceModel != null) {
                        Type expectedType = resourceModel.type;
                        Object expectedValue = converter.convertValue(singleResource.getValue(),
                                singleResource.getType(), expectedType, path);
                        node = LwM2mSingleResource.newResource(node.getId(), expectedValue, expectedType);
                    }
                }
            } catch (JsonSyntaxException e) {
                throw new InvalidRequestException(e, "unable to parse json to tlv:%s", e.getMessage());
            }
            return node;
        } else if ("text/plain".equals(contentType)) {
            String content = IOUtils.toString(req.getInputStream(), req.getCharacterEncoding());
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            return LwM2mSingleResource.newStringResource(rscId, content);
        }
        throw new InvalidRequestException("content type %s not supported", req.getContentType());
    }

    private long extractTimeout(HttpServletRequest req) {
        // get content format
        String timeoutParam = req.getParameter(TIMEOUT_PARAM);
        long timeout;
        if (timeoutParam != null) {
            try {
                timeout = Long.parseLong(timeoutParam) * 1000;
            } catch (NumberFormatException e) {
                timeout = DEFAULT_TIMEOUT;
            }
        } else {
            timeout = DEFAULT_TIMEOUT;
        }
        return timeout;
    }
    
    private void processFirmwareUpload(Registration registration, String target, HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException, InterruptedException {

        byte[] firmwareData = readFirmwareData(req);

        if (firmwareData != null && firmwareData.length > 0) {

            WriteRequest request = new WriteRequest(ContentFormat.OPAQUE, 5, 0, 0, firmwareData);
            WriteResponse cResponse = server.send(registration, request, TIMEOUT_FIRMWARE_UPDATE);

            processDeviceResponse(req, resp, cResponse);

        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format("no body in request %s", req.getPathInfo()).flush();
        }
    }
    
    private byte[] readFirmwareData(HttpServletRequest req) throws IOException, ServletException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int numBytes = 0;
        Collection<Part> parts = req.getParts();
    
        int i = 0;
        for (Part part : parts) {
            if (part.getName().equalsIgnoreCase("uploadfile")) {
                InputStream inputStream = part.getInputStream();
                int read = -1;
                byte[] buffer = new byte[1024];
                while ((read = inputStream.read(buffer)) != -1) {
                    numBytes += read;
                    outputStream.write(buffer, 0, read);
                }
                break;
            }
            i++;
        }
        
        return outputStream.toByteArray();
    }
}
