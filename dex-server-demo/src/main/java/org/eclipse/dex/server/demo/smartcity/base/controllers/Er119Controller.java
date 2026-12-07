package org.eclipse.dex.server.demo.smartcity.base.controllers;

import java.util.Date;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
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

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.smartcity.base.models.Er119;
import org.eclipse.dex.server.demo.smartcity.base.services.Er119Service;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "er119")
@Path("/er119")
@Consumes({MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON})
public class Er119Controller {
	
private static final Logger LOG = LoggerFactory.getLogger(Er112vController.class);
	
	Er119Service er119Service;
	
	@Inject
	public Er119Controller (Er119Service er119Service) {
		this.er119Service = er119Service;		
	}
	
	@Operation(description = "119 긴급출동 조회", responses = {
            @ApiResponse(responseCode = "200", description = "All list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
//    @Permission("user/account/read")
    @Permission("events/119F/read")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findAll(@Context HttpServletRequest req) {
		Response response;				
		
		SearchParam searchParam = null;
		
		String filter = Er119.DEFAULT_FILTER;
		
		Object result;
		
		String filterJsonString;
		
        try {

            if (req.getParameterMap().size() > 0) {
                searchParam = new SearchParam(req, null);
            }

            if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
                filter = searchParam.getFilter();
            }

            result = er119Service.findAll(searchParam);

            filterJsonString = JsonUtil.getFilterJsonString(result, filter);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }
        
	    return response;
	}
	
	 @Operation(description = "119 긴급출동 개별 조회", responses = {
	            @ApiResponse(responseCode = "200", description = "data"),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "404", description = "Seq not found."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @GET
	    @Path("/{seq}")
//	    @Permission(value = "user/account/read"/*, allow_self = true*/)
	    @Permission("events/119F/read")
	    @Produces({MediaType.APPLICATION_JSON})
	    public Response findOneBySeq(@PathParam("seq") Long seq) {
	        Response response;
	        
	        String filter =  Er119.DEFAULT_FILTER;

	        try {

	            if (seq == null) {
	                throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
	            }

	            Er119 find = er119Service.findOneByErId(seq);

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
	
	  @Operation(description = "119 긴급출동 등록", responses = {
	            @ApiResponse(responseCode = "200", description = "data create success."),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @POST
//	    @Permission("user/account/write")
	    @Permission("events/119F/write")
	    @Consumes({MediaType.APPLICATION_JSON})
	    @Produces({MediaType.APPLICATION_JSON})
	    public Response insertOne(Er119 er119) {

	        Response response;
	        
	        String filter =  Er119.DEFAULT_FILTER;

	        try {

	            if (er119 == null) {
	                throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
	            }

	            er119.setInserted(new Date());

	            Er119 inserted = er119Service.insertOne(er119);

	            String filterJsonString = JsonUtil.getFilterJsonString(inserted, filter);
	            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

	        } catch (Exception e) {
	            response = ErrorResponseHelper.createErrorResponse(e);
	            e.printStackTrace();
	        }

	        return response;
	    }
	  
	  @Operation(description = "119 긴급출동 단일 수정", responses = {
	            @ApiResponse(responseCode = "200", description = "data update success."),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @PUT
	    @Path("/{seq}")
//	    @Permission(value = "user/account/write"/*, allow_self = true, need_passwd_check = true*/)
	    @Permission("events/119F/write")
	    @Consumes({MediaType.APPLICATION_JSON})
	    @Produces(MediaType.APPLICATION_JSON)
	    public Response updateTemplate(Er119 er119, @PathParam("seq") Long seq) {
	        Response response;
	        String filter =  Er119.DEFAULT_FILTER;

	        try {

	            Er119 updated = er119Service.updateOne(seq, er119);

	            String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);

	            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

	        } catch (Exception e) {
	            response = ErrorResponseHelper.createErrorResponse(e);
	            e.printStackTrace();
	        }

	        return response;
	    }
	  
	  @Operation(description = "119 긴급출동 다중 삭제", responses = {
	            @ApiResponse(responseCode = "200", description = "Sms template remove success."),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "404", description = "Seq not found."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @DELETE
	    @Path("/{seq_list}")
//	    @Permission("user/account/delete")
	    @Permission("events/119F/write")
	    @Consumes(MediaType.TEXT_PLAIN)
	    @Produces({MediaType.APPLICATION_JSON})
	    public Response deleteSms(@PathParam("seq_list") String list) {

	        Response response;
	        String[] seqList = list.split(",");

	        try {

	            if (seqList.length == 0) {
	                throw new GwanakException(Response.Status.BAD_REQUEST, "Invalid request.");
	            }

	            er119Service.delete(seqList);

	            response = Response.status(Response.Status.OK).build();

	        } catch (Exception e) {
	            response = ErrorResponseHelper.createErrorResponse(e);
	            e.printStackTrace();
	        }

	        return response;
	    }

}
