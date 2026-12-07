package org.eclipse.dex.server.demo.controllers;

import java.util.Arrays;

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
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.db.models.Tracker;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.TrackerService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Tracker")
@Path("/values/trackers")
public class TrackerController {
		
	private static final Logger LOG = LoggerFactory.getLogger(TrackerController.class);
	TrackerService service;
	
	@Inject
	public TrackerController(TrackerService service) {
		this.service = service;		
	}
	
	@Operation(description = "Tracker 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Tracker."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{tracker_id}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findOneByTrackerID(@Context HttpServletRequest req, @PathParam("tracker_id") long id)
	{		
		
		Response response;				    			
			 
		Tracker find = service.findOneByTrackerID(id);
		
		if(find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		String filterJsonString = JsonUtil.getFilterJsonString(find, Tracker.DEFAULT_FILTER);					
		response = Response.status(Status.OK).entity(filterJsonString).build();   				
		
		return response;
	}
	
	@Operation(description = "Tracker 전체 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Tracker list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findTrackerList(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
	
		Response response;				
		
		String filter = StringUtils.isBlank(searchParam.getFilter()) ? Tracker.DEFAULT_FILTER : searchParam.getFilter();								
		String filterJsonString = JsonUtil.getFilterJsonString(service.findTrackerList(searchParam), filter);		 	
		
		response = Response.status(Status.OK).entity(filterJsonString).build();							return response;
	}	
	
	@Operation(description = "Tracker 등록", responses = {
            @ApiResponse(responseCode = "200", description = "Tracker create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Consumes({MediaType.APPLICATION_JSON })
	@Produces({MediaType.APPLICATION_JSON})
	public Response insert(Tracker tracker, @Context UriInfo uriInfo) {	
	      
		Response response;
		String filter = Tracker.DEFAULT_FILTER;	   		    	    			   
	    
	    String filterJsonString = JsonUtil.getFilterJsonString(service.insert(tracker), filter);						
	    response = Response.status(Status.OK).entity(filterJsonString).build();		
	    
	    return response;   
	}		
		
	@Operation(description = "Tracker 수정", responses = {
            @ApiResponse(responseCode = "200", description = "Tracker update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "404", description = "Tracker not found."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT	
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateTrackerByTrackerID(Tracker tracker) {

		Response response;	
		
		String filterJsonString = JsonUtil.getFilterJsonString(service.update(tracker),Tracker.DEFAULT_FILTER);	
		
		response = Response.status(Status.OK).entity(filterJsonString).build();					
		return response;
	}

	@Operation(description = "Tracker 다중 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "Tracker remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "404", description = "Tracker not found."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/{tracker_id_list}")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON})
	public Response deleteTrackers(@PathParam("tracker_id_list") String trackerlist) {		
		
		Response response;
		
		String[] tempTrackers = trackerlist.split(",");
		Long[] arrayTrackers = new Long[tempTrackers.length];		
		
		for (int i = 0; i < tempTrackers.length; i++) {
			arrayTrackers[i] = Long.parseLong(tempTrackers[i]);
		}
		
		service.deleteTrackers(Arrays.asList(arrayTrackers));			
		response = Response.status(Status.OK).build();			
		
		return response;
	}
	
}
