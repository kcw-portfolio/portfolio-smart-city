package org.eclipse.dex.server.demo.smartcity.base.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.db.models.UserPermission;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.UserPermissionService;
import org.eclipse.dex.server.demo.services.UserService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Event Auth")
@Path("/events/auth")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class EventAuthController {

	private static final Logger LOG = LoggerFactory.getLogger(EventAuthController.class);

	UserService uService;
	UserPermissionService uPermissionService;

	@Inject
	public EventAuthController(UserService uService, UserPermissionService uPermissionService) {
		this.uService = uService;
		this.uPermissionService = uPermissionService;
	}
	
	@Operation(description = "사용자 권한 검색", responses = {
            @ApiResponse(responseCode = "200", description = "Permission."),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "Permission not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/matches")
	@Permission("user/permission/read")
	public Response searchPermission(@BeanParam SearchParam searchParam) {
		
		Response response = null;		
//		String filter = User.DEFAULT_FILTER;
		String filter = null;
		
		String seq = null;
		
		if(searchParam == null) {
        	throw new GwanakException(Status.BAD_REQUEST, "searchParam is null");
		}
		
		seq = searchParam.getPermission();
				
		ResultDataTable matchResult = uService.findAllByPermissions(seq, searchParam);
		
		String filterJsonString = JsonUtil.getFilterJsonString(matchResult, filter);			
		
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		return response;
	}

	@Operation(description = "사용자 계정 이벤트 권한 추가/수정", responses = {
            @ApiResponse(responseCode = "200", description = "User list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "404", description = "Tracker not found."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @PUT
    @Path("/{seq}")
    @Permission("user/account/write")
	@Consumes({ MediaType.APPLICATION_JSON})
    @Produces({ MediaType.APPLICATION_JSON})
	public Response addUserEventsAuth(@Context HttpServletRequest req, @PathParam("seq") Long seq,  @RequestBody HashMap<String, Object> map) {
		
		Response response = null;
		String filter = User.DEFAULT_FILTER;
		
		try {
			
			LoginInfo loginInfo = LoginInfo.getLoginInfo(req);
			List<String> list = new ArrayList<>();
			
//			Long userSeq = Long.valueOf((int) map.get("userSeq"));

			List<Integer> seqs = (List<Integer>) map.get("permissions"); //.stream().map(x -> Long.valueOf(x)).collect(Collectors.toList());
			
			for(Integer s : seqs) {
				UserPermission permission = uPermissionService.findOneBySeq(Long.valueOf(s));
				list.add(permission.getId());
			}

			User user = new User();
			user.setSeq(seq);
			user.setPermissions(list.toArray(new String[list.size()]));

			User result = uService.update(user, loginInfo);
			
			String filterJsonString = JsonUtil.getFilterJsonString(result, filter);		
			response = Response.status(Status.OK).entity(filterJsonString).build();				
			
		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;

	}
	
}
