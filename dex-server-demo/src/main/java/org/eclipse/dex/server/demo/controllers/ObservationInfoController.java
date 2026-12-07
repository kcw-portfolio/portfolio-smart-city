package org.eclipse.dex.server.demo.controllers;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.ObservationInfo;
import org.eclipse.dex.server.demo.services.ObservationInfoService;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Observation Info")
@Path("/observations")
@Produces({ MediaType.APPLICATION_JSON})
@Consumes({ MediaType.APPLICATION_JSON})
public class ObservationInfoController {

	private static final Logger LOG = LoggerFactory.getLogger(ObservationInfoController.class);

	ObservationInfoService service;
	
	@Inject
	public ObservationInfoController(ObservationInfoService service) {
		this.service = service;		
	}
	
	@Operation(description = "ObservationInfo 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ObservationInfo."),
            @ApiResponse(responseCode = "400", description = "Bad request."),    
            @ApiResponse(responseCode = "404", description = "ObservationInfo not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{obsevationInfo_id}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findOneByObservationInfoID(@PathParam("obsevationInfo_id") long observationInfoId)
	{			     
	    Response response;	        
	  			
    	ObservationInfo observationInfo = service.findOneByObservationInfoID(observationInfoId);	    	
    	response = Response.status(Status.OK).entity(observationInfo).build();	    			
	    
	    return response;
	}
	
	@Operation(description = "ObservationInfo 전체 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ObservationInfo list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),              
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findObservationInfoList(@Context HttpServletRequest req, @QueryParam("endpoint") String endpoint, @BeanParam SearchParam searchParam) {	
	
		Response response;			
			
		ResultDataTable result = endpoint != null ? service.findAllByEndpoint(endpoint, searchParam) : service.findAll(searchParam);			
		response = Response.status(Status.OK).entity(searchParam.getPage() == null ? result.getData() : result).build();		
		
		return response;			
	}	
	
	@Operation(description = "ObservationInfo 등록", responses = {
            @ApiResponse(responseCode = "200", description = "ObservationInfo create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST	
	public Response insert(ObservationInfo observationInfo) {
		
		Response rtnResponse = null;		
		
		ObservationInfo inserted = service.insert(observationInfo);
		rtnResponse = Response.status(Status.OK).entity(inserted).build();			
		
		return rtnResponse;
	}
	
	@Operation(description = "ObservationInfo 등록", responses = {
            @ApiResponse(responseCode = "200", description = "ObservationInfo create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/endpoint")
	public Response insertObservation(@QueryParam("endpoint") String endpoint, @QueryParam("path") String path) {		 
	
		Response rtnResponse = null;	
		
		ObservationInfo inserted = service.insert(endpoint, path);
		rtnResponse = Response.status(Status.OK).entity(inserted).build();			
		
		return rtnResponse;
	}		
		
	@Operation(description = "Endpoint의 모든 ObservationInfo 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "ObservationInfo delete success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),    
            @ApiResponse(responseCode = "404", description = "ObservationInfo not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE	
	public Response deleteObservationAll(@QueryParam("endpoint") String endpoint) {		 
	
		Response rtnResponse = null;		
		
		service.deleteByEndpoint(endpoint);
		rtnResponse = Response.status(Status.OK).build();	
		
		return rtnResponse;
	}
	
	@Operation(description = "ObservationInfo 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "ObservationInfo delete success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),    
            @ApiResponse(responseCode = "404", description = "ObservationInfo not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/{observationInfo_id_list}")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON})
	public Response deleteObservationInfos(@PathParam("observationInfo_id_list") String observationInfolist) {
		
		Response rtnResponse = null;
		
		String[] tempObservationInfos = observationInfolist.split(",");
		Long[] arrayObservationInfos = new Long[tempObservationInfos.length];			
			
		for (int i = 0; i < tempObservationInfos.length; i++) {
			arrayObservationInfos[i] = Long.parseLong(tempObservationInfos[i]);
		}
		
		service.deleteObservationInfos(arrayObservationInfos);			
		rtnResponse = Response.status(Status.OK).build();	
		
		return rtnResponse;
	}
	
}
