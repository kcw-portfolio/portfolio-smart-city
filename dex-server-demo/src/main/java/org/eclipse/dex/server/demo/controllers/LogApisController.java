package org.eclipse.dex.server.demo.controllers;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.db.models.LogApis;
import org.eclipse.dex.server.demo.services.LogApisService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "LogApis")
@Path("/logs/apis")
public class LogApisController {
	
	private static final Logger LOG = LoggerFactory.getLogger(LogApisController.class);
	
	LogApisService service;
	
	@Inject
	public LogApisController(LogApisService service) {
		this.service = service;
	}
	
	@Operation(description = "전체 api 로그 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "log api list."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAll(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		
		Response rtnResponse = null;				
		
		String filter = LogApis.DEFAULT_FILTER;		
		
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {			
			filter = searchParam.getFilter();
		}
		
		ResultDataTable result = service.findAll(searchParam);
		
		String filterJsonString = JsonUtil.getFilterJsonString(result, filter);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	

		return rtnResponse;
	}	


}
