package org.eclipse.dex.server.demo.controllers;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.security.PublicKey;
import java.security.cert.X509Certificate;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.StreamingOutput;
import javax.ws.rs.core.UriInfo;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.db.HibSecurityStore;
import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.SecurityService;
import org.eclipse.dex.server.demo.servlet.json.HibSecurityDeserializer;
import org.eclipse.dex.server.demo.servlet.json.HibSecuritySerializer;
import org.eclipse.dex.server.demo.servlet.json.PublicKeySerDes;
import org.eclipse.dex.server.demo.servlet.json.SecurityDeserializer;
import org.eclipse.dex.server.demo.servlet.json.SecuritySerializer;
import org.eclipse.dex.server.demo.servlet.json.X509CertificateSerDes;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.eclipse.dex.server.security.SecurityInfo;
import org.eclipse.dex.server.security.SecurityStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.eclipsesource.json.JsonObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "LwM2M Security")
@Path("/securities")
public class SecurityController {

	private static final Logger LOG = LoggerFactory.getLogger(SecurityController.class);

	SecurityService service;		
	
	private final SecurityStore securityStore;
	
	private PublicKey serverPublicKey;
	
	private X509Certificate serverCertificate;

	private final Gson gsonSer;
	private final Gson gsonDes;
	
	private final Gson gsonSerServer;
	private final Gson gsonDesServer;
	
	private final PublicKeySerDes publicKeySerDes;
	
	private final X509CertificateSerDes certificateSerDes;	

	@Inject
	public SecurityController(SecurityStore securityStore, SecurityService service) {
		this.securityStore = securityStore;
		this.service = new SecurityService();
		
		if(securityStore instanceof HibSecurityStore) {
			this.serverPublicKey = ((HibSecurityStore)securityStore).getServerPublicKey();
			this.serverCertificate = ((HibSecurityStore)securityStore).getServerCertificate();
		}		

		//Client용
		GsonBuilder builder = new GsonBuilder();		
		builder.registerTypeAdapter(HibSecurity.class, new HibSecuritySerializer());
		this.gsonSer = builder.create();

		builder = new GsonBuilder();
		builder.registerTypeAdapter(HibSecurity.class, new HibSecurityDeserializer());		
		this.gsonDes = builder.create();
		LOG.debug("this.gsonSer : " + this.gsonSer);
		LOG.debug("this.gsonDes : " + this.gsonDes);
		
		publicKeySerDes = new PublicKeySerDes();		
		certificateSerDes = new X509CertificateSerDes();
		
		//Server용
		GsonBuilder builderServer = new GsonBuilder();
		builderServer.registerTypeAdapter(SecurityInfo.class, new SecuritySerializer());
		this.gsonSerServer = builderServer.create();
		
		builderServer = new GsonBuilder();
		builderServer.registerTypeAdapter(SecurityInfo.class, new SecurityDeserializer());
		this.gsonDesServer = builderServer.create();
		
		LOG.debug("this.gsonSerServer : " + this.gsonSerServer);
		LOG.debug("this.gsonDesServer : " + this.gsonDesServer);
	}	
	
	@Operation(description = "Server Security 정보 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Server securityInfo."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/server")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findSecurityListServer(@Context HttpServletRequest req) {	
		
		Response response = null;						
		JsonObject security = new JsonObject();		
		
		if (serverCertificate != null) {
			security.add("certificate", certificateSerDes.jSerialize(serverCertificate));               
        } else if (serverPublicKey != null) {
        	security.add("pubkey", publicKeySerDes.jSerialize(serverPublicKey));               
        }
		
		StreamingOutput stream = new StreamingOutput() {
			@Override
			public void write(OutputStream os) throws IOException, WebApplicationException {
				Writer writer = new BufferedWriter(new OutputStreamWriter(os));
				os.write(security.toString().getBytes("UTF-8"));
				writer.flush();
			}
		};
		
		response = Response.status(Status.OK).entity(stream).build();			
		return response;		
	}
	
	@Operation(description = "SecurityInfo 전체 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "All SecurityInfo list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),              
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/clients")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findSecurityListClients3(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {		
		
		Response response = null;		
			
		ResultDataTable result = service.findAll(searchParam);
		
		String json = this.gsonSer.toJson(result.getTotal() == 0 ? result.getData() : result);
		
		StreamingOutput stream = new StreamingOutput() {
            @Override
            public void write(OutputStream os) throws IOException, WebApplicationException {
                Writer writer = new BufferedWriter(new OutputStreamWriter(os));
				os.write(json.getBytes("UTF-8"));
                writer.flush();
            }
        };
        
        response = Response.status(Status.OK).entity(stream).build();		
		return response;
	}	
	
	@Operation(description = "SecurityInfo 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "SecurityInfo."),
            @ApiResponse(responseCode = "400", description = "Bad request."),              
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/clients/{security_id}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findOneSecurityByID(@PathParam("security_id") int id)
	{	    
	    Response response = null;	    	
    	HibSecurity hibSecurity = service.findOneSecurityByID(id);

    	StreamingOutput stream = convertStream(hibSecurity);
    	
    	if(stream == null) {	    		
    		throw new GwanakException(Status.NOT_FOUND, "Convert error.");
    	} 
    	
    	response = Response.status(Status.OK).entity(stream).build();	    
	    return response;
	}
	
	@Operation(description = "SecurityInfo 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "SecurityInfo."),
            @ApiResponse(responseCode = "400", description = "Bad request."),   
            @ApiResponse(responseCode = "404", description = "SecurityInfo not found."),   
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/clients/endpoints/{endpoint}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findOneSecurityByEndPoint(@PathParam("endpoint") String endpoint)
	{	
		Response response = null;		
	    
	    HibSecurity hibSecurity = new HibSecurity();	   
	        			
    	hibSecurity = service.findOneSecurityByEndpoint(endpoint);   	
    	
    	StreamingOutput stream = convertStream(hibSecurity);
    	
    	if(stream == null) {
    		throw new GwanakException(Status.NOT_FOUND, "Convert error.");
    	} 
    	
    	response = Response.status(Status.OK).entity(stream).build();	 	    
	    return response;
	}	
	
	@Operation(description = "SecurityInfo identity 중복 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),              
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/clients/identities/exists")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response pskIdentityCheck(String identity, @Context HttpServletRequest req)
	{		
		boolean message =false; 		
		
		if(StringUtils.isBlank(identity)){	    	
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Identity"));
		}	
		
		Long count = service.findSecurityCount(null, null, identity); 						
		
		if(count == 0) {
			message = true;
		} 		
	
		return Response.status(Status.OK).entity(message).build();		
	}

	@Operation(description = "SecurityInfo 등록", responses = {
            @ApiResponse(responseCode = "200", description = "SecurityInfo create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),              
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/clients")
	@Consumes({MediaType.APPLICATION_JSON })
	@Produces({MediaType.APPLICATION_JSON})
	public Response insert(@Context UriInfo uriInfo,@Context HttpServletRequest req, @RequestBody(content = {
			@Content(examples = {
					@ExampleObject(name = "psk", value = "{\"securityInfo\":{\"endpoint\":\"psk-test\",\"psk\":{\"identity\":\"psk-test\",\"key\":\"747408\"}}}"),
					@ExampleObject(name = "rpk", value = "{\"securityInfo\":{\"endpoint\":\"rpk-test\",\"rpk\":{\"x\":\"081ec747e6f53f12768e538cba2ce80f9e746306f4506768119ebe91d591171d\",\"y\":\"ee20dc702405eba65bd9c55ceb43d45f4e967af0ef2f6286ddcc47e460507c5b\",\"params\":\"secp256r1\"}}}"),
					@ExampleObject(name = "x509", value = "{\"securityInfo\":{\"endpoint\":\"x509-test\",\"x509\":true}}")})}) String securityInfo) throws JsonSyntaxException, JsonIOException, IOException {

		Response response = null;
	
		String rpkModeString;
		HibSecurity hibSecurity = null;  	   
	    	
    	try {
    		hibSecurity = gsonDes.fromJson(securityInfo, HibSecurity.class);
    	}catch(Exception e) {
    		throw new GwanakException(Status.BAD_REQUEST, e.getMessage());
    	}	    	
    	 
    	if(hibSecurity.getEndpoint() == null) {	    
    		throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("endpoint"));
	    }        	
    	
    	//동일한 Endpiont 찾기	   
    	HibSecurity checkHibSecurity = service.findOneSecurityByEndpoint(hibSecurity.getEndpoint());
    	
    	if(checkHibSecurity != null) {
    		throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Endpoint"));
    	}   		     	   
	    
	    //Identity 동일 데이터 체크-고유해야함
	    if(hibSecurity.getIdentity() !=null && !"".equalsIgnoreCase(hibSecurity.getIdentity())){		       	
    		if(service.findSecurityCount(null, null, hibSecurity.getIdentity()) > 0) {	    			
    			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Identity"));  			
    		}		     
	    }		   
	    
	    HibSecurity rtnHibSecurity = service.insert(hibSecurity);	  		 
	    	    
	    if(rtnHibSecurity.getRawPublicKey()!=null) {
	    	rpkModeString = gsonSer.toJson(rtnHibSecurity, HibSecurity.class);
	    	response = Response.status(Status.CREATED).entity(rpkModeString).build();
	    } else {	    	
	    	response = Response.status(Status.CREATED).entity(rtnHibSecurity).build();
	    }	    
	    
	    return response;	    
	}
	
	@Operation(description = "Security 중복 등록 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),              
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/clients/endpoints/exists")
	@Consumes({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
	@Produces({MediaType.APPLICATION_JSON})
	public Response isExistSecurity(String endpoint, @Context UriInfo uriInfo,@Context HttpServletRequest req) throws JsonSyntaxException, JsonIOException, IOException {
		
		Response rtnResponse = null;		
		
		rtnResponse = Response.status(Status.OK).entity(
				service.findOneSecurityByEndpoint(endpoint) == null).build();		
		return rtnResponse;				
	}	
	
	@Operation(description = "SecurityInfo 수정", responses = {
            @ApiResponse(responseCode = "200", description = "SecurityInfo update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),     
            @ApiResponse(responseCode = "404", description = "SecurityInfo not found."),     
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/clients")
	@Consumes({ MediaType.APPLICATION_JSON})
	@Produces(MediaType.APPLICATION_JSON)
	public Response update(@Context UriInfo uriInfo,@Context HttpServletRequest req, @RequestBody(content = {
			@Content(examples = {
					@ExampleObject(name = "psk", value = "{\"securityId\":0,\"securityInfo\":{\"endpoint\":\"psk-test\",\"psk\":{\"identity\":\"psk-update\",\"key\":\"747408\"}}}"),
					@ExampleObject(name = "rpk", value = "{\"securityId\":0,\"securityInfo\":{\"endpoint\":\"rpk-test\",\"rpk\":{\"x\":\"081ec747e6f53f12768e538cba2ce80f9e746306f4506768119ebe91d591171d\",\"y\":\"ee20dc702405eba65bd9c55ceb43d45f4e967af0ef2f6286ddcc47e460507c5b\",\"params\":\"secp256r1\"}}}"),
					@ExampleObject(name = "x509", value = "{\"securityId\":0,\"securityInfo\":{\"endpoint\":\"x509-test\",\"x509\":true}}")})}) String securityInfo) throws JsonSyntaxException, JsonIOException, IOException {
	
		Response response = null;
		
		String rpkModeString;	
		HibSecurity hibSecurity = null;  			
	    	
    	try {	    	
    		hibSecurity = gsonDes.fromJson(securityInfo, HibSecurity.class);
    	}catch(Exception e) {    		
    		throw new GwanakException(Status.BAD_REQUEST, e.getMessage());
    	}
    	
    	if(hibSecurity.getSecurityId() == null  || hibSecurity.getEndpoint() == null) {
	        throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("SecurityId | Endpoint"));
	    }   	
    		 
    	HibSecurity checkHibSecurity = service.findOneSecurityByEndpoint(hibSecurity.getEndpoint());   	
    	
    	if(checkHibSecurity == null) {
    		throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
    	}
	    	
    	hibSecurity.setSecurityId(checkHibSecurity.getSecurityId());		    
	    HibSecurity updatedHibSecurity = null;
	    
    	updatedHibSecurity = service.update(hibSecurity);  		    

	    if(updatedHibSecurity.getRawPublicKey()!=null) {
	    	rpkModeString = gsonSer.toJson(updatedHibSecurity, HibSecurity.class);
	    	response = Response.status(Status.CREATED).entity(rpkModeString).build();
	    } else {	    	
	    	response = Response.status(Status.CREATED).entity(updatedHibSecurity).build();
	    }   
	    
	    return response;
	}

	@Operation(description = "SecurityInfo 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "SecurityInfo remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),     
            @ApiResponse(responseCode = "404", description = "SecurityInfo not found."),     
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Produces(MediaType.APPLICATION_JSON)
	@Path("/clients/{security_id}")
	public Response deleteSecurity(@PathParam("security_id") int  id) {		
		
		Response response = null;			
		
		HibSecurity checkHibSecurity = service.findOneSecurityByID(id);    
		
		if(checkHibSecurity == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		service.delete(checkHibSecurity.getSecurityId());
		response = Response.status(Status.OK).build();			
		
		return response;   
	}
	
	@Operation(description = "SecurityInfo 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "SecurityInfo remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),     
            @ApiResponse(responseCode = "404", description = "SecurityInfo not found."),     
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Produces(MediaType.APPLICATION_JSON)
	@Path("/clients/endpoints/{endpoint}")
	public Response deleteSecurity(@PathParam("endpoint") String  endpoint) {
		Response response = null;				
		HibSecurity checkHibSecurity = service.findOneSecurityByEndpoint(endpoint);  
		
		if(checkHibSecurity == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		service.delete(checkHibSecurity.getSecurityId());   
		
		response = Response.status(Status.OK).build();		
		return response;		
	}
	
	private StreamingOutput convertStream(HibSecurity hibSecurity) {

		String json = this.gsonSer.toJson(hibSecurity);
		StreamingOutput stream = new StreamingOutput() {
			@Override
			public void write(OutputStream os) throws IOException, WebApplicationException {
				Writer writer = new BufferedWriter(new OutputStreamWriter(os));			
				os.write(json.getBytes("UTF-8"));
				writer.flush();
			}
		};
		
		return stream;
	}
}
