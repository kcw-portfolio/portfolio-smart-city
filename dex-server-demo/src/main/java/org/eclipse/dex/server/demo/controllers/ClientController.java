package org.eclipse.dex.server.demo.controllers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.core.ResponseCode;
import org.eclipse.dex.core.attributes.AttributeSet;
import org.eclipse.dex.core.model.LwM2mModel;
import org.eclipse.dex.core.model.ObjectLoader;
import org.eclipse.dex.core.model.ResourceModel;
import org.eclipse.dex.core.model.ResourceModel.Type;
import org.eclipse.dex.core.model.StaticModel;
import org.eclipse.dex.core.node.LwM2mNode;
import org.eclipse.dex.core.node.LwM2mObjectInstance;
import org.eclipse.dex.core.node.LwM2mPath;
import org.eclipse.dex.core.node.LwM2mSingleResource;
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
import org.eclipse.dex.core.request.exception.InvalidRequestException;
import org.eclipse.dex.core.request.exception.RequestCanceledException;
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
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.enums.ObservationRemove;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.DeviceService;
import org.eclipse.dex.server.demo.servlet.json.LwM2mNodeDeserializer;
import org.eclipse.dex.server.demo.servlet.json.LwM2mNodeSerializer;
import org.eclipse.dex.server.demo.servlet.json.RegistrationSerializer;
import org.eclipse.dex.server.demo.servlet.json.ResponseSerializer;
import org.eclipse.dex.server.demo.utils.MagicLwM2mValueConverter;
import org.eclipse.dex.server.registration.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Lwm2m Access")
@Path("/clients")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class ClientController {

	private static final Logger LOG = LoggerFactory.getLogger(ClientController.class);

	private static final String FORMAT_PARAM = "format";
	private static final String TIMEOUT_PARAM = "timeout";
	private static final String REPLACE_PARAM = "replace";

	private static final String COMMAND_PARAM = "command";
	private static final String WRITE_ATTRIBUTES_VALUE = "writeAttributes";
	private static final String CANCEL_PARAMETER_VALUE = "cancelParameter";

	private static final long DEFAULT_TIMEOUT = 5000; // ms
	
	private static final long TIMEOUT_FIRMWARE_UPDATE = 15 * 60 * 1000; // 15 min

	private static final long serialVersionUID = 1L;
	
	private final DexServer server;
	
	private Gson gson;
	
	private final LwM2mModel model;
	
	private final MagicLwM2mValueConverter converter;
	
	private List<DataRecorder> recorders = new ArrayList<>();

	private DeviceService deviceService = new DeviceService();
	
	public ClientController(DexServer server) {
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
	
	@Inject
	public ClientController(DexServer server, DataRecorder dataRecorder) {
		this(server);
		this.recorders.add(dataRecorder);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAllClients() {
		
		Response response;		
			
		Collection<Registration> registrations = new ArrayList<>();
		
		for (Iterator<Registration> iterator = deviceService.findAllActiveDevicRegistrations().iterator(); iterator
				.hasNext();) {
			registrations.add(iterator.next());
		}
		
		String json = this.gson.toJson(registrations.toArray(new Registration[] {}));
		response = Response.status(Status.OK).entity(json).build();	

		return response;
	}

	@GET
	@Path("/{endpoint}")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByEndpoint(@PathParam("endpoint") String endpoint) {
		Response response;
		
		Device find = deviceService.findOneById(endpoint);

		Registration registration = find != null ? find.getRegistration() : null;
		
		if(registration == null) {
			throw new GwanakException(Status.BAD_REQUEST, "no registered client with id '" + endpoint +"'");
		}

		String json = this.gson.toJson(registration);
		response = Response.status(Status.OK).entity(json).build();		

		return response;
	}

	@GET
	@Path("/{endpoint}/{lwm2m_path:.*}/discover")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response sendDiscover(@Context HttpServletRequest req,
			@PathParam("lwm2m_path") String lwm2mPath, @PathParam("endpoint") String endpoint) throws InterruptedException {

		Response response;	
			
		String target = lwm2mPath;
		String[] path = lwm2mPath.split("/");
		Device find = deviceService.findOneById(endpoint);
		Registration registration = find != null ? find.getRegistration() : null;
			
		if(path.length > 4) {
			throw new GwanakException(Status.BAD_REQUEST, "Invalild Path.");
		}			
		
		if(registration == null) {
			throw new GwanakException(Status.BAD_REQUEST, "no registered client with id '" + endpoint +"'");
		}	
			
		// create & process request
        DiscoverRequest request = new DiscoverRequest(target);
        DiscoverResponse cResponse = server.send(registration, request, extractTimeout(req));
              
		response = processDeviceResponse(cResponse);
		return response;
	}

	@GET
	@Path("/{endpoint}/{lwm2m_path:.*}")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response readAndObserveCancelOld(@Context HttpServletRequest req, @PathParam("lwm2m_path") String lwm2mPath, @PathParam("endpoint") String endpoint) throws InterruptedException {
		
		Response response;
		
		String target = lwm2mPath;
		Device find = deviceService.findOneById(endpoint);
		Registration registration = find != null ? find.getRegistration() : null;
		
		if(registration == null) {
			throw new GwanakException(Status.BAD_REQUEST, "no registered client with id '" + endpoint +"'");
		}		
					
		if (req.getParameter(COMMAND_PARAM) != null	&& CANCEL_PARAMETER_VALUE.equals(req.getParameter(COMMAND_PARAM))) {
			/**
	         *     Observation Cancel
	         *     /{endpoint}/{objectId}/{objectInstanceId}/{resourceId}?command=cancelParameter                  
	         **/
			
			LOG.info("observe cancel Old.......................");	
			
			Observation observation = null;
            LwM2mPath lwPath = new LwM2mPath(target);

            for (Observation obs : server.getObservationService().getObservations(registration)) {
                
                if (lwPath.equals(obs.getPath())) {
                  observation = obs;
                }
            }
            
            if(observation == null) {
            	throw new GwanakException(Status.BAD_REQUEST, "no registered observation with path '" +  target + "'");
            }            
                              
            CancelObservationRequest request = new CancelObservationRequest(observation);
            CancelObservationResponse cResponse = server.send(registration, request, DEFAULT_TIMEOUT);                                       

            // db Observation delete                        
            try {                                
                ObservationInfoManager.remove(endpoint, target, ObservationRemove.OBSERVE);
            } catch (GwanakException e) {                                        
                e.printStackTrace();
            }            
            
            response = Response.status(Status.OK).build();            
							
		}else {
			// /clients/endPoint/LWRequest : do LightWeight M2M read request on a given client.            
			
			// get content format
            String contentFormatParam = req.getParameter(FORMAT_PARAM);
            ContentFormat contentFormat = contentFormatParam != null
                    ? ContentFormat.fromName(contentFormatParam.toUpperCase())
                    : null;
                    
            // create & process request
            ReadRequest request = new ReadRequest(contentFormat, target);
            ReadResponse cResponse = server.send(registration, request, extractTimeout(req));
            response = processDeviceResponse(cResponse);
            
            if(cResponse != null && cResponse.isSuccess()) {
            	for(DataRecorder d : recorders) {
            		d.saveToCurrentDB(registration, request.getPath(), cResponse);
            	}
            }
		}	

		return response;
	}
	
	@PUT
	@Path("/{endpoint}/{lwm2m_path:.*}")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response writeRequest(@Context HttpServletRequest req, Map<String,Object> reqContent,
			@PathParam("lwm2m_path") String lwm2mPath, @PathParam("endpoint") String endpoint) throws IOException, InterruptedException {

		Response response;			
			
		String target = lwm2mPath;
		String[] path = StringUtils.split(lwm2mPath, '/');
		Device find =  deviceService.findOneById(endpoint);
		Registration registration = find != null ? find.getRegistration() : null;        
        
        if(registration == null) {
			throw new GwanakException(Status.BAD_REQUEST, "no registered client with id '" + endpoint +"'");
		}	        
        	
    	if(WRITE_ATTRIBUTES_VALUE.equals(req.getParameter(COMMAND_PARAM))) {
    		/* old web support */
    		
    		String validQueryString = StringUtils.strip(req.getQueryString().toLowerCase().replaceAll("command=writeattributes", ""), "&");        
    		AttributeSet attributes = AttributeSet.parse(validQueryString);
    		
    		WriteAttributesRequest request = new WriteAttributesRequest(target, attributes);
            WriteAttributesResponse cResponse = server.send(registration, request, extractTimeout(req));
            response = processDeviceResponse(cResponse);     
    		
    	}else if(path.length >= 3 && "attributes".equals(path[path.length - 1])){
    		// create & process request WriteAttributes request
            target = StringUtils.removeEnd(target, path[path.length - 1]);
            AttributeSet attributes = AttributeSet.parse(req.getQueryString());
            WriteAttributesRequest request = new WriteAttributesRequest(target, attributes);
            WriteAttributesResponse cResponse = server.send(registration, request, extractTimeout(req));
            response = processDeviceResponse(cResponse);
    	}else {
    		// Write Request.
    		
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
            LwM2mNode node = extractLwM2mNode(target, req, new LwM2mPath(target), reqContent);
            WriteRequest request = new WriteRequest(replace ? Mode.REPLACE : Mode.UPDATE, contentFormat, target,
                    node);
            WriteResponse cResponse = server.send(registration, request, extractTimeout(req));
            response = processDeviceResponse(cResponse);                     
    	}        	    

		return response;
	}
		
	@POST
	@Path("/{endpoint}/{lwm2m_path:.*}/observe")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response observeRequest(@Context HttpServletRequest req, @PathParam("lwm2m_path") String lwm2mPath, @PathParam("endpoint") String endpoint) throws InterruptedException {

		Response response;			
			
		String target = lwm2mPath;
		Device find =  deviceService.findOneById(endpoint);
		Registration registration = find != null ? find.getRegistration() : null;  
        
        if(registration == null) {
			throw new GwanakException(Status.BAD_REQUEST, "no registered client with id '" + endpoint +"'");
		}            	
        	
        // get content format
        String contentFormatParam = req.getParameter(FORMAT_PARAM);
        ContentFormat contentFormat = contentFormatParam != null
                ? ContentFormat.fromName(contentFormatParam.toUpperCase())
                : null;

        // create & process request
        ObserveRequest request = new ObserveRequest(contentFormat, target);
        ObserveResponse cResponse = server.send(registration, request, extractTimeout(req));
        response = processDeviceResponse(cResponse);
        
        if (cResponse.getCode() == ResponseCode.CONTENT) {                                            
            ObservationInfoManager.saveOrUpdate(endpoint, target, true, null);                        
        }            
        
		return response;
	}
	
	@POST
	@Path("/{endpoint}/{lwm2m_path:.*}")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response executeAndCreateRequest(@Context HttpServletRequest req, Map<String,Object> reqContent,
			@PathParam("lwm2m_path") String lwm2mPath, @PathParam("endpoint") String endpoint) throws IOException, InterruptedException, ServletException {

		Response response;		
			
		String target = lwm2mPath;
		String[] path = lwm2mPath.split("/");
		Device find =  deviceService.findOneById(endpoint);
		Registration registration = find != null ? find.getRegistration() : null;
		
		if(registration == null) {
			throw new GwanakException(Status.BAD_REQUEST, "no registered client with id '" + endpoint +"'");
		}         
       
    	if(path.length == 3) {        	
        	
    		String params = null;
            
            if (target.contains("/5/0/0")) {                    
              
                byte[] firmwareData = readFirmwareData(req);
                
                if(firmwareData == null || firmwareData.length == 0) {
                	throw new GwanakException(Status.BAD_REQUEST, "no body in request " +  req.getPathInfo());
                }            

                WriteRequest request = new WriteRequest(ContentFormat.OPAQUE, 5, 0, 0, firmwareData);
                WriteResponse cResponse = server.send(registration, request, TIMEOUT_FIRMWARE_UPDATE);

                response = processDeviceResponse(cResponse);
                
            }else {
            	// /clients/endPoint/LWRequest : do LightWeight M2M execute request on a given client.
                
            	if (req.getContentLength() > 0) {
                    params = IOUtils.toString(req.getInputStream(), StandardCharsets.UTF_8);
                }
            	
                ExecuteRequest request = new ExecuteRequest(target, params);
                ExecuteResponse cResponse = server.send(registration, request, extractTimeout(req));
                response = processDeviceResponse(cResponse);                
            }   
    		
    	}else {        		
    		// /clients/endPoint/LWRequest : do LightWeight M2M create request on a given client.
    		
    		// get content format
            String contentFormatParam = req.getParameter(FORMAT_PARAM);
            ContentFormat contentFormat = contentFormatParam != null
                    ? ContentFormat.fromName(contentFormatParam.toUpperCase())
                    : null;

            // create & process request
            LwM2mNode node = extractLwM2mNode(target, req, new LwM2mPath(target), reqContent);
            
            if(!(node instanceof LwM2mObjectInstance)) {
            	throw new GwanakException(Status.BAD_REQUEST, "payload must contain an object instance");
            }            
           
            CreateRequest request;
            if (node.getId() == LwM2mObjectInstance.UNDEFINED) {
                request = new CreateRequest(contentFormat, target,
                        ((LwM2mObjectInstance) node).getResources().values());
            } else {
                request = new CreateRequest(contentFormat, target, (LwM2mObjectInstance) node);
            }

            CreateResponse cResponse = server.send(registration, request, extractTimeout(req));
            response = processDeviceResponse(cResponse);            
    	}	        	       
       
		return response;
	}
	
	@DELETE
	@Path("/{endpoint}/{lwm2m_path:.*}/observe")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response observeCanelRequest(@Context HttpServletRequest req, @PathParam("lwm2m_path") String lwm2mPath, @PathParam("endpoint") String endpoint) {	
			
		String target = lwm2mPath;		
		Device find =  deviceService.findOneById(endpoint);
		Registration registration = find != null ? find.getRegistration() : null;
        
        if(registration == null) {
			throw new GwanakException(Status.BAD_REQUEST, "no registered client with id '" + endpoint +"'");
		}      
        
        // /clients/endPoint/LWRequest/observe : cancel observation for the given resource.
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
                ObservationInfoManager.remove(endpoint, target, ObservationRemove.OBSERVE);
            } catch (GwanakException e) {                        
                e.printStackTrace();
            }
    	}           
       
		return Response.status(Status.OK).build();
	}
	
	@DELETE
	@Path("/{endpoint}/{lwm2m_path:.*}")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteInstance(@Context HttpServletRequest req, @PathParam("lwm2m_path") String lwm2mPath, @PathParam("endpoint") String endpoint) throws InterruptedException {

		Response response;	
			
		String target = lwm2mPath;		
		Device find =  deviceService.findOneById(endpoint);
		Registration registration = find != null ? find.getRegistration() : null;       
        
        if(registration == null) {
			throw new GwanakException(Status.BAD_REQUEST, "no registered client with id '" + endpoint +"'");
		}        
        
        // /clients/endPoint/LWRequest/ : delete instance        
        DeleteRequest request = new DeleteRequest(target);
        DeleteResponse cResponse = server.send(registration, request, extractTimeout(req));
        response = processDeviceResponse(cResponse);       
       
		return response;
	}
	
	private Response processDeviceResponse(LwM2mResponse cResponse) {

        if (cResponse == null) {
            throw new GwanakException(Status.GATEWAY_TIMEOUT, "Request timeout.");            
        } 
        
        return Response.status(Status.OK).entity(this.gson.toJson(cResponse)).build();
    }

    private LwM2mNode extractLwM2mNode(String target, HttpServletRequest req, LwM2mPath path, Map<String,Object> reqContent) throws IOException {
        String contentType = StringUtils.substringBefore(req.getContentType(), ";");
        if ("application/json".equals(contentType)) {
            LwM2mNode node;           
            try {
                node = gson.fromJson(gson.toJson(reqContent), LwM2mNode.class);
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
