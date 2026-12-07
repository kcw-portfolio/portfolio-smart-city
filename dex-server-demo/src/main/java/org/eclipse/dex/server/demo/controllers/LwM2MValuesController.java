package org.eclipse.dex.server.demo.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.DashboardService;
import org.eclipse.dex.server.demo.services.Lwm2mControlService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.sisyphsu.dateparser.DateParserUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Dashboard")
@Path("/lwm2m/values")
public class LwM2MValuesController {

    private static final Logger LOG = LoggerFactory.getLogger(LwM2MValuesController.class);

    DashboardService service;
    Lwm2mControlService _control;
    
    static final String DATASET_KEY = "dataset";
    static final String PERIOD_KEY = "period";
    
    @Inject
    public LwM2MValuesController(DashboardService service, Lwm2mControlService controlService){
    	this.service = service;
    	this._control = controlService;    	
    }
    
    @Operation(description = "기간내 숫자타입 감시 데이터 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Read success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @POST
    @Path("/numerics")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces({ MediaType.APPLICATION_JSON })
    public Response findValues(Map<String, Object> reqMap, @Context HttpServletRequest req) {

    	Response response = null;	
		    
	    String periodStr = (String) reqMap.get(PERIOD_KEY);
	    
	    if(periodStr == null) {
	    	throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Period"));
	    }
	    
	    String[] splitedPeriod = periodStr.split("~");
	    
	    Map<String, List<Object>> tempResult = service.findValueInPeriod(
	    		DateParserUtils.parseDate(splitedPeriod[0]), DateParserUtils.parseDate(splitedPeriod[1]), (List<String>) reqMap.get(DATASET_KEY), false);
	    
	    Map<String, Object> finalResult = new HashMap<>();
	    
	    finalResult.put(DATASET_KEY, tempResult);    

	    response = Response.status(Status.OK).entity(finalResult).build();
		return response;
    }  

    @Operation(description = "마지막 숫자타입 감시 데이터 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Read success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @POST
    @Path("/numerics/currents")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces({ MediaType.APPLICATION_JSON })
    public Response findValuesCurrentData(Map<String, Object> reqMap, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;
		Map<String, Map<String, Float>>	resultFormat = new HashMap<>();	
	    List<String> resourceList = (List<String>) reqMap.get(DATASET_KEY);

	    if (resourceList.size() > 0) {	    	
	    	Map<String, Float> tempResult = service.findLastNumberValue(resourceList);	
	    	
			resultFormat = new HashMap<>();				
			resultFormat.put(DATASET_KEY, tempResult);
	    }	   

	    rtnResponse = Response.status(Status.OK).entity(resultFormat).build();
		return rtnResponse;
    }
    
    @Operation(description = "기간내 문자 타입 감시 데이터 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Read success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @POST
    @Path("/strings")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces({ MediaType.APPLICATION_JSON })
    public Response findStrings(Map<String, Object> reqMap, @Context HttpServletRequest req) {
    	    	
    	Response response = null;	
		    
	    String periodStr = (String) reqMap.get(PERIOD_KEY);
	    
	    if(periodStr == null) {
	    	throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Period"));
	    }
	    
	    String[] splitedPeriod = periodStr.split("~");
	    
	    Map<String, List<Object>> tempResult = service.findValueInPeriod(
	    		DateParserUtils.parseDate(splitedPeriod[0]), DateParserUtils.parseDate(splitedPeriod[1]), (List<String>) reqMap.get(DATASET_KEY), true);
	    
	    Map<String, Object> finalResult = new HashMap<>();
	    
	    finalResult.put(DATASET_KEY, tempResult);    

	    response = Response.status(Status.OK).entity(finalResult).build();
		return response;		
    }
    
    @Operation(description = "마지막 문자타입 감시 데이터 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Read success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @POST
    @Path("/strings/currents")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces({ MediaType.APPLICATION_JSON })
    public Response findStringValuesCurrentData(Map<String, Object> reqMap, @Context HttpServletRequest req) {
	
		Response rtnResponse = null;
		Map<String, Map<String, String>>	resultFormat = new HashMap<>();	
	    List<String> resourceList = (List<String>) reqMap.get(DATASET_KEY);

	    if (resourceList.size() > 0) {			
			Map<String, String> tempResult = service.findLastStringValue(resourceList);	
			
			resultFormat = new HashMap<>();				
			resultFormat.put(DATASET_KEY, tempResult);
	    }

	    rtnResponse = Response.status(Status.OK).entity(resultFormat).build();	
		return rtnResponse;
    }
    
    @Operation(description = "자원 통계", responses = {
            @ApiResponse(responseCode = "200", description = "success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @POST
    @Path("/summaries")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces({ MediaType.APPLICATION_JSON })
    public Response getSummaries(Map<String, Object> reqMap, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;   
	    Map<String,Object> result = service.summary(reqMap);	
	    
	    rtnResponse = Response.status(Status.OK).entity(result).build();		
		return rtnResponse;
    }
}
