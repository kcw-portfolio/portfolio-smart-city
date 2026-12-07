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
import org.eclipse.dex.server.demo.smartcity.base.models.Mg;
import org.eclipse.dex.server.demo.smartcity.base.services.MgService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "mg")
@Path("/mg")
@Consumes({MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON})
public class MgController {
	
private static final Logger LOG = LoggerFactory.getLogger(Er112vController.class);
	
	MgService mgService;
	
	@Inject
	public MgController(MgService mgService) {
		this.mgService = mgService;		
	}
	
	@Operation(description = "사회적 약자 지원서비스 조회", responses = {
            @ApiResponse(responseCode = "200", description = "All list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
//    @Permission("user/account/read")
	@Permission("events/DSC/read")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findAll(@Context HttpServletRequest req) {
		Response response;				
		
		SearchParam searchParam = null;
		
		String filter = Mg.DEFAULT_FILTER;
		
		Object result;
		
		String filterJsonString;
		
        try {

            if (req.getParameterMap().size() > 0) {
                searchParam = new SearchParam(req, null);
            }

            if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
                filter = searchParam.getFilter();
            }

            result = mgService.findAll(searchParam);

            filterJsonString = JsonUtil.getFilterJsonString(result, filter);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }
        
	    return response;
	}
	
	 @Operation(description = "사회적 약자 지원서비스 조회", responses = {
	            @ApiResponse(responseCode = "200", description = "data"),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "404", description = "Seq not found."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @GET
	    @Path("/{seq}")
//	    @Permission(value = "user/account/read"/*, allow_self = true*/)
		@Permission("events/DSC/read")
	    @Produces({MediaType.APPLICATION_JSON})
	    public Response findOneBySeq(@PathParam("seq") Long seq) {
	        Response response;
	        
	        String filter = Mg.DEFAULT_FILTER;

	        try {

	            if (seq == null) {
	                throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
	            }

	            Mg find = mgService.findOneByMgId(seq);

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
	
	  @Operation(description = "사회적 약자 지원서비스 등록", responses = {
	            @ApiResponse(responseCode = "200", description = "data create success."),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @POST
//	    @Permission("user/account/write")
		@Permission("events/DSC/write")
	    @Consumes({MediaType.APPLICATION_JSON})
	    @Produces({MediaType.APPLICATION_JSON})
	    public Response insertOne(Mg mg) {

	        Response response;
	        
	        String filter = Mg.DEFAULT_FILTER;

	        try {

	            if (mg == null) {
	                throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
	            }

	            mg.setInserted(new Date());

	            Mg inserted = mgService.insertOne(mg);

	            String filterJsonString = JsonUtil.getFilterJsonString(inserted, filter);
	            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

	        } catch (Exception e) {
	            response = ErrorResponseHelper.createErrorResponse(e);
	            e.printStackTrace();
	        }

	        return response;
	    }
	  
	  @Operation(description = "사회적 약자 지원서비스 단일 수정", responses = {
	            @ApiResponse(responseCode = "200", description = "data update success."),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @PUT
	    @Path("/{seq}")
//	    @Permission(value = "user/account/write"/*, allow_self = true, need_passwd_check = true*/)
		@Permission("events/DSC/write")
	    @Consumes({MediaType.APPLICATION_JSON})
	    @Produces(MediaType.APPLICATION_JSON)
	    public Response updateTemplate(Mg mg, @PathParam("seq") Long seq) {
	        Response response;
	        String filter = Mg.DEFAULT_FILTER;

	        try {

	            Mg updated = mgService.updateOne(seq, mg);

	            String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);

	            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

	        } catch (Exception e) {
	            response = ErrorResponseHelper.createErrorResponse(e);
	            e.printStackTrace();
	        }

	        return response;
	    }
	  
	  @Operation(description = "사회적 약자 지원서비스 다중 삭제", responses = {
	            @ApiResponse(responseCode = "200", description = "Sms template remove success."),
	            @ApiResponse(responseCode = "400", description = "Bad request."),
	            @ApiResponse(responseCode = "404", description = "Seq not found."),
	            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	    @DELETE
	    @Path("/{seq_list}")
//	    @Permission("user/account/delete")
		@Permission("events/DSC/write")
	    @Consumes(MediaType.TEXT_PLAIN)
	    @Produces({MediaType.APPLICATION_JSON})
	    public Response deleteSms(@PathParam("seq_list") String list) {

	        Response response;
	        String[] seqList = list.split(",");

	        try {

	            if (seqList.length == 0) {
	                throw new GwanakException(Response.Status.BAD_REQUEST, "Invalid request.");
	            }

	            mgService.delete(seqList);

	            response = Response.status(Response.Status.OK).build();

	        } catch (Exception e) {
	            response = ErrorResponseHelper.createErrorResponse(e);
	            e.printStackTrace();
	        }

	        return response;
	    }

}
