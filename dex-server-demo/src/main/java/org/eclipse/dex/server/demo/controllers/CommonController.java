package org.eclipse.dex.server.demo.controllers;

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

import org.eclipse.dex.server.demo.db.models.Setting;
import org.eclipse.dex.server.demo.services.CommonService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "commons")
@Path("/commons")
@Consumes({MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON})
public class CommonController {
		
	private static final Logger LOG = LoggerFactory.getLogger(CommonController.class);
	
	CommonService service;
	
	@Inject
	public CommonController(CommonService service) {
		this.service = service;		
	}
		
	@Operation(description = "전체 서버 설정 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "All setting list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/settings")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response getSettingAll(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		Response response;				
			
		ResultDataTable result = service.findAll();
			
		String filterJsonString = JsonUtil.getFilterJsonString(result, null);		
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		
	    return response;
	}
	
	@Operation(description = "분류에 속하는 전체 설정 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "All setting list in classification."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/settings/{classification}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response getSettingByClassfication(@PathParam("classification") String classification) {
		
		Response response;		
		
		classification = classification.toUpperCase();
	
		ResultDataTable result = service.findAllByClassification(classification);
		
		String filterJsonString = JsonUtil.getFilterJsonString(result, null);		
		response = Response.status(Status.OK).entity(filterJsonString).build();				
		
	    return response;	   
	}
	
	@Operation(description = "분류에 포함되는 개별 설정 조회.", responses = {
            @ApiResponse(responseCode = "200", description = "Setting."),
            @ApiResponse(responseCode = "400", description = "Bad request."),       
            @ApiResponse(responseCode = "404", description = "Setting not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/settings/{classification}/{key}")
	@Consumes({MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON})
	public Response getSettingByClassficationNKey(@PathParam("classification") String classification, @Parameter(description = "구분 키") @PathParam("key") String key) {
		
		Response response;
					
		Setting find = service.findOneByClassificationAndKey(classification.toUpperCase(), key);						   
		response =  Response.status(find != null ? Status.OK : Status.NOT_FOUND).entity(find).build();	
		
	    return response;	
	}
	
	@Operation(description = "서버 설정 등록", responses = {
            @ApiResponse(responseCode = "200", description = "Setting create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/settings")
	@Consumes({MediaType.APPLICATION_JSON })
	@Produces({MediaType.APPLICATION_JSON})
	public Response insertSetting(Setting setting, @Context UriInfo uriInfo) {
		
		Response response;		
			
	    Setting rtnSetting = service.insert(setting);	   
	    response = Response.status(Status.OK).entity(rtnSetting).build();		
		
	    return response;	       
	}
	
	@Operation(description = "서버 설정 수정", responses = {
            @ApiResponse(responseCode = "200", description = "Setting create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),   
            @ApiResponse(responseCode = "404", description = "Setting not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})	
	@PUT
	@Path("/settings")
	@Consumes({ MediaType.APPLICATION_JSON})
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateSettingBySeq(Setting setting)
	{			
		Response response;				
		
    	Setting updatedSetting = service.update(setting);	 	
	    response = Response.status(Status.OK).entity(updatedSetting).build();	    	 	
		
	    return response;			
	}
	
	@Operation(description = "서버 설정 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "Setting remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),   
            @ApiResponse(responseCode = "404", description = "Setting not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})	
	@DELETE
	@Path("/settings/{seq}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response deleteSettingBySeq(@Parameter(description = "시퀀스") @PathParam("seq") long  seq) {
		
		Response response;		
			
		service.deleteBySeq(seq);
	    response = Response.status(Status.OK).build();	    	  	
		
	    return response;		   
	}
	
	@Operation(description = "분류에 속하는 전체 서버 설정 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "Setting remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),   
            @ApiResponse(responseCode = "404", description = "Setting not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})	
	@DELETE
	@Path("/settings/classification/{classification}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response deleteSettingByClassification(@Parameter(description = "삭제할 분류") @PathParam("classification") String classification) {
		
		Response response;				
		
		service.deleteByClassification(classification);		
	    response = Response.status(Status.OK).build();	 	
		
	    return response;	
	}

	@Operation(description = "서버 설정 개별 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "Setting remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),   
            @ApiResponse(responseCode = "404", description = "Setting not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})	
	@DELETE
	@Path("/settings/key/{classification}/{key}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response deleteSettingByClassficationNKey(@Parameter(description = "삭제할 분류") @PathParam("classification") String classification, @Parameter(description = "구분 키") @PathParam("key") String key) {
		
		Response response;
			
		service.deleteByClassificationAndKey(classification,key);		
	    response = Response.status(Status.OK).build();	    	
		
		return response;	   
	}	
	
}
