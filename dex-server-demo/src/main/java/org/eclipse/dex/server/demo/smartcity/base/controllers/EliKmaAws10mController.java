package org.eclipse.dex.server.demo.smartcity.base.controllers;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaAws10m;
import org.eclipse.dex.server.demo.smartcity.base.services.EliKmaAws10mService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "events/eliKmaAws10m")
@Path("/events")
@Consumes({MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON})
public class EliKmaAws10mController {
	
	private static final Logger LOG = LoggerFactory.getLogger(EliFoaForestMapController.class);
	
	EliKmaAws10mService eliKmaAws10mService;
	
	@Inject
	public EliKmaAws10mController(EliKmaAws10mService eliKmaAws10mService) {
		this.eliKmaAws10mService = eliKmaAws10mService;		
	}
		
	@Operation(description = "기상정보 aws 조회", responses = {
            @ApiResponse(responseCode = "200", description = "All list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/eka10")
//    @Permission("user/account/read")
    @Permission("events/DUC/read")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findAll(@Context HttpServletRequest req) {
		Response response;				
		
		SearchParam searchParam = null;
		
		String filter = EliKmaAws10m.DEFAULT_FILTER;
		
		Object result;
		
		String filterJsonString;
		
        try {

            if (req.getParameterMap().size() > 0) {
                searchParam = new SearchParam(req, null);
            }

            if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
                filter = searchParam.getFilter();
            }

            result = eliKmaAws10mService.findAll(searchParam);

            filterJsonString = JsonUtil.getFilterJsonString(result, filter);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }
        
	    return response;
	}
	
	 @Operation(description = "기상정보 aws 개별 조회", responses = {
	            @ApiResponse(responseCode = "200", description = "data"),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "404", description = "Seq not found."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @GET
	    @Path("/eka10/{seq}")
//	    @Permission(value = "user/account/read"/*, allow_self = true*/)
	    @Permission("events/DUC/read")
	    @Produces({MediaType.APPLICATION_JSON})
	    public Response findOneBySeq(@PathParam("seq") Long seq) {
	        Response response;
	        
	        String filter = EliKmaAws10m.DEFAULT_FILTER;

	        try {

	            if (seq == null) {
	                throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
	            }

	            EliKmaAws10m find = eliKmaAws10mService.findOneBySeq(seq);

	            if (find == null) {
	                throw new GwanakException(Response.Status.NOT_FOUND, "data not exist.");
	            }

	            String filteredJsonString = JsonUtil.getFilterJsonString(find, filter);
	            response = Response.status(Response.Status.OK).entity(filteredJsonString).build();

	        } catch (Exception e) {
	            response = ErrorResponseHelper.createErrorResponse(e);
	            e.printStackTrace();
	        }

	        return response;
	    }

}
