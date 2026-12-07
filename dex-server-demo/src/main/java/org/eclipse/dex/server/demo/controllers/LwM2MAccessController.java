package org.eclipse.dex.server.demo.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.auto.ObservationInfoManager;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.enums.LwM2MRequestType;
import org.eclipse.dex.server.demo.enums.ObservationRemove;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.DashboardService;
import org.eclipse.dex.server.demo.services.Lwm2mControlService;
import org.eclipse.dex.server.demo.utils.LwM2MAsyncRequestHelper;
import org.eclipse.dex.server.demo.utils.RequestTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Extention")
@Path("/lwm2m/accesses")
public class LwM2MAccessController {

	private static final Logger LOG = LoggerFactory.getLogger(LwM2MAccessController.class);

	DashboardService service;
	Lwm2mControlService _control;	
	LwM2MAsyncRequestHelper helper;
	
	static final String KEY = "dataset";
	
	@Inject
	public LwM2MAccessController(LwM2MAsyncRequestHelper helper, DashboardService dashboardService, Lwm2mControlService controlService) {
		this.helper = helper;
		this.service = dashboardService;
		this._control = controlService;		
	}

	/**
	 * multiple observed resource values
	 * 
	 * @author protyliss
	 * @param body
	 * @return
	 */
	@Operation(description = "다중 자원 감시", responses = {
            @ApiResponse(responseCode = "200", description = "Success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/observes")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response observes(Map<String, Object> body) {
		
		Map<String, Map<String,Object>> result = null;
		Response response = null;	
			
		if(!body.containsKey(KEY)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}				
		
		List<String> dataset = (List<String>) body.get(KEY);		
		
		List<RequestTask> tasks = helper.createTaskFromDataSet(dataset, LwM2MRequestType.OBSERVE);

		result = helper.sendAllRequest(tasks);
		
		result.get(KEY).forEach((key,value) -> {
			if(value != null) {
				String[] splitedPath = key.split("/", 2);
				ObservationInfoManager.saveOrUpdate(splitedPath[0], splitedPath[1], true, null);
			}
		});			
		
		response = Response.status(Status.OK).entity(result).build();			
		return response;
	}

	/**
	 * multiple read resource values
	 * 
	 * @author protyliss
	 * @param body
	 * @return
	 */
	@Operation(description = "다중 자원 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Read success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/reads")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response reads(Map<String, Object> body) {		
		
		Response response = null;		
			
		if(!body.containsKey(KEY)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		List<String> dataset = (List<String>) body.get(KEY);		
		
		response = Response.ok().entity(_control.readValues(dataset)).build();
		return response;
	}

	@Operation(description = "다중 자원 감시(Watch : SSE(x))", responses = {
            @ApiResponse(responseCode = "200", description = "Observe success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/watches")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response watches(Map<String, Object> body, @Context HttpServletRequest req) {	

		Map<String, Map<String,Object>> result = null;
		Response response;		
			
		if(!body.containsKey(KEY) || ((List<String>) body.get(KEY)).isEmpty()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		List<String> dataset = (List<String>) body.get(KEY);					
			
		List<RequestTask> tasks = helper.createTaskFromDataSet(dataset, LwM2MRequestType.OBSERVE);

		result = helper.sendAllRequest(tasks);
		
		result.get(KEY).forEach((key,value) -> {
			if(value != null) {
				String[] splitedPath = key.split("/", 2);
				ObservationInfoManager.saveOrUpdate(splitedPath[0], splitedPath[1], null, true);
			}
		});				
		
		response = Response.status(Status.OK).entity(result).build();
		return response;
	}	

	@Operation(description = "다중 자원 감시(Look : SSE(o))", responses = {
            @ApiResponse(responseCode = "200", description = "Observe success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/looks")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response looks(Map<String, Object> body, @Context HttpServletRequest req) {		

		Map<String, Map<String,Object>> result = new HashMap<>();		
	
		Response response;	
			
		if(!body.containsKey(KEY) || ((List<String>) body.get(KEY)).isEmpty()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		List<String> dataset = (List<String>) body.get(KEY);	
			
		List<RequestTask> tasks = helper.createTaskFromDataSet(dataset, LwM2MRequestType.OBSERVE);

		result = helper.sendAllRequest(tasks);
		
		User currentUser = (User) req.getSession().getAttribute("LOGIN");		
		if(currentUser != null) {
			result.get(KEY).forEach((key,value) -> {
				if(value != null && !currentUser.getAllowedEvent().contains(key)) {
					currentUser.getAllowedEvent().add(key);						
				}
			});	
		}				
		
		response = Response.status(Status.OK).entity(result).build();
		return response;
	}
	
	@Operation(description = "다중 자원 감시 해제(Watch : SSE(x))", responses = {
            @ApiResponse(responseCode = "200", description = "Observation remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/watches")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response unWatches(Map<String, Object> body, @Context HttpServletRequest req) {		
	
		Response response;	
			
		if(!body.containsKey(KEY) || ((List<String>) body.get(KEY)).isEmpty()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		List<String> dataset = (List<String>) body.get(KEY);					
			
		List<RequestTask> tasks = helper.createTaskFromDataSet(dataset, LwM2MRequestType.OBSERVE_CANCEL);
		
		Map<String, Map<String,Object>> requestResult = helper.sendAllRequest(tasks);	
		
		requestResult.get(KEY).forEach((key,value) -> {
			if(value != null) {
				String[] splitedPath = key.split("/", 2);
				try {
					ObservationInfoManager.remove(splitedPath[0], splitedPath[1], ObservationRemove.WATCH);
				} catch (GwanakException e) {							
					e.printStackTrace();
				}
			}
		});				
		
		response = Response.status(Status.OK).build();
		return response;
	}
	
	@Operation(description = "다중 자원 감시 해제(Look : SSE(o))", responses = {
            @ApiResponse(responseCode = "200", description = "Observation remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/looks")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response unLooks(Map<String, Object> body, @Context HttpServletRequest req) {	
		
		Response response;	
			
		if(!body.containsKey(KEY) || ((List<String>) body.get(KEY)).isEmpty()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		List<String> dataset = (List<String>) body.get(KEY);	
		
		List<RequestTask> tasks = helper.createTaskFromDataSet(dataset, LwM2MRequestType.OBSERVE_CANCEL);
		
		Map<String, Map<String,Object>> requestResult = helper.sendAllRequest(tasks);					
		
		User currentUser = (User) req.getSession().getAttribute("LOGIN");
		
		if(currentUser != null) {
			requestResult.get(KEY).forEach((key,value) -> {
				if(value != null && currentUser.getAllowedEvent().contains(key)) {							
					currentUser.getAllowedEvent().remove(key);			
				}
			});	
		}	
		
		response = Response.status(Status.OK).build();
		return response;
	}

	@Operation(description = "다중 자원 감시 해제", responses = {
            @ApiResponse(responseCode = "200", description = "Success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/observes")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response unObserves(Map<String, Object> body) {
		
		Map<String, Map<String,Object>> result = null;
		Response response = null;		
			
		if(!body.containsKey(KEY) || ((List<String>) body.get(KEY)).isEmpty()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}				
		
		List<String> dataset = (List<String>) body.get(KEY);		
		
		List<RequestTask> tasks = helper.createTaskFromDataSet(dataset, LwM2MRequestType.OBSERVE_CANCEL);

		result = helper.sendAllRequest(tasks);
		
		result.get(KEY).forEach((key,value) -> {
			if(value != null) {
				String[] splitedPath = key.split("/", 2);
				
				try {
					ObservationInfoManager.remove(splitedPath[0], splitedPath[1], ObservationRemove.OBSERVE);
				} catch (GwanakException e) {							
					e.printStackTrace();
				}
			}
		});			
		
		response = Response.status(Status.OK).entity(result).build();				
		return response;
	}
}
