package org.eclipse.dex.server.demo.controllers;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.db.models.UserPermission;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.LoginService;
import org.eclipse.dex.server.demo.services.UserActivateHistoriesService;
import org.eclipse.dex.server.demo.services.UserLevelService;
import org.eclipse.dex.server.demo.services.UserPermissionService;
import org.eclipse.dex.server.demo.services.UserService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.Login;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.bohnman.squiggly.Squiggly;
import com.github.bohnman.squiggly.util.SquigglyUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "User Auth")
@Path("/users")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class UserAuthController {
		
	private static final Logger LOG = LoggerFactory.getLogger(UserAuthController.class);
	
	private LoginService loginService;
	private UserService userService;
	private UserPermissionService authRightService;
	private UserLevelService authLevelService;
	private UserActivateHistoriesService historyService = new UserActivateHistoriesService();
	
	private static final String FILTER = "seq,id,name,name_en,phone,email,alias,inserted,updated,level[id,name,name_en,rights,permissions],permissions,domain[seq,name,parent,arrange]";
	
	DateFormat format = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
	
	@Inject
	public UserAuthController(LoginService loginService, UserService userService, UserPermissionService authRightService, UserLevelService authLevelService) {
		this.loginService = loginService;	
		this.userService = userService;	
		this.authRightService = authRightService;	
		this.authLevelService = authLevelService;	
	}
	
	//================== 로그인 관련 Start =========================
	@Operation(description = "사용자 로그인", responses = {
            @ApiResponse(responseCode = "200", description = "Login success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "401", description = "id or password not matched."),         
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST	
	@Path("/login")
	@Produces({ MediaType.APPLICATION_JSON })
    public Response login(@Context HttpServletRequest req,Login login) {
        Response response = null;     
        String jsonString;	        
	  			   
    	boolean result = loginService.checkLogin(login.getId(), login.getPassword(), (String)req.getHeader("Origin")); 
    	
    	if (result) {	    	
    		
    		User find = userService.findOneById(login.getId(), null);   
    		
    		//
//    		ModelMapper mapper = ModelMapperUtils.getModelMapper();
//    		UserDto res = mapper.map(find, UserDto.class);
//    		res.setPermissions(find.getPermissions());
    		//
    		jsonString = JsonUtil.getFilterJsonString(find, User.DEFAULT_FILTER);	
    		
    		if(jsonString != null) {	    			
    			HttpSession session= req.getSession(true);		    				
				session.setAttribute("LOGIN", find);						
				session.setMaxInactiveInterval(Integer.parseInt(AppConfig.getProperties().getProperty("sessionTimeout")));						
		
				printSessionInfo(session);
				
				response = Response.status(Status.OK).entity(jsonString).build();
				
				//로그인 성공시 사용자 접속이력 등록
				historyService.insertHistory(find, req);
    		}	    			
    	}else {	    			    		    		
    		response = ErrorResponseHelper.createErrorResponse(new GwanakException(Status.UNAUTHORIZED, "id or password not matched."));	    		
    	}	
	    
        return response;
    }
	
	@Operation(description = "사용자 로그아웃 (Get)", responses = {
            @ApiResponse(responseCode = "200", description = "Logout success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET	
	@Path("/logout")
	@Produces(MediaType.APPLICATION_JSON)
	public Response findLogoutGet(@Context HttpServletRequest req, @QueryParam("id") String id) {
		
		Response response;	
		HttpSession session= req.getSession(false);
		
		if(session != null) {
			User user = (User) session.getAttribute("LOGIN");
//			UserDto user = (UserDto) session.getAttribute("LOGIN");
			req.setAttribute("INFO", user);
			session.setAttribute("LOGIN", null);
			session.invalidate();	
		}		
				
		response = Response.status(Status.OK).entity(true).build();
	    return response;
	}
	
	@Operation(description = "사용자 로그아웃 (Post)", responses = {
            @ApiResponse(responseCode = "200", description = "Logout success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST	
	@Path("/logout")
	@Produces(MediaType.APPLICATION_JSON)
	public Response findLogoutPost(@Context HttpServletRequest req,Login login) {		
		
		Response response;		
			
		HttpSession session= req.getSession(false);
		
		if(session != null) {
			User user = (User) session.getAttribute("LOGIN");
//			UserDto user = (UserDto) session.getAttribute("LOGIN");
			req.setAttribute("INFO", user);
			session.setAttribute("LOGIN", null);
			session.invalidate();	
		}	
		
		response = Response.status(Status.OK).entity(true).build();	
	    return response;
	}
	
	@Operation(description = "사용자 세션 복원", responses = {
            @ApiResponse(responseCode = "200", description = "Restore success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST	
	@Path("/login/restore")
	@Produces({ MediaType.APPLICATION_JSON })
    public Response findLoginReload(@Context HttpServletRequest req, Login login) {

		Response response = Response.status(Status.OK).entity(false).build();		
		
		HttpSession session= req.getSession(false);		
		
		String jsonString;
	    ObjectMapper mapper = Squiggly.init(new ObjectMapper(), FILTER);
			
		User loginData = null;
		
		if(session != null) {
			loginData = (User) session.getAttribute("LOGIN");	
			
			if (loginData != null && loginData.getId().equals(login.getId())) {					
				jsonString = SquigglyUtils.stringify(mapper, loginData);
				response = Response.status(Status.OK).entity(jsonString).build();
			} 
		
			printSessionInfo(session);
		}		 	
		
		return response;
	}
		
	//================== 로그인 관련 End =========================
	
	
	//================== 사용자 등급 관리(Level List) 관련 Start =========================
	//api/auth/rights : authRights
	
	@Operation(description = "사용자 권한 전체 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "UserPermission list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),               
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/permissions")
	@Permission("user/permission/read")
	public Response getAuthRightsAll(@Context HttpHeaders header, @Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
	
		Response response = null;	
		ResultDataTable result;
		
		String filterJsonString, filter = StringUtils.isBlank(searchParam.getFilter()) ? UserPermission.DEFAULT_FILTER : searchParam.getFilter();		
		
		result = authRightService.findAll(searchParam);
		
		filterJsonString = JsonUtil.getFilterJsonString(result, filter);   							
		response = Response.status(Status.OK).entity(filterJsonString).build();
		
		return response;
	}

	@Operation(description = "사용자 권한 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "UserPermission."),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "UserPermission not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/permissions/{userPermission_seq}")
	@Permission("user/permission/read")
	public Response getAuthRight(@Context HttpHeaders header, @PathParam("userPermission_seq") long seq) {
		
		Response response = null;	
		UserPermission find = authRightService.findOneBySeq(seq);
		
		if(find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		String filter = UserPermission.DEFAULT_FILTER;	

		String filterJsonString = JsonUtil.getFilterJsonString(find, filter);
		
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		return response;
	}

	@Operation(description = "사용자 권한 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "UserPermission."),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "UserPermission not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/permissions/ids/{userPermission_id}")
	@Permission("user/permission/read")
	public Response getAuthRight(@Context HttpHeaders header, @PathParam("userPermission_id") String id,
			@QueryParam("name") String name) {
		
		Response response = null;				
			
		UserPermission find = StringUtils.isBlank(name) ? authRightService.findOneById(id) :
			authRightService.findOneByIdAndName(id, name);
		
		if(find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		String filterJsonString = JsonUtil.getFilterJsonString(find, FILTER);				
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}

	@Operation(description = "사용자 권한 중복 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE."),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "UserPermission not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/permissions/ids/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response checkAuthRightById(String id) {
		
		Response response = null;				

		UserPermission find = authRightService.findOneById(id);		
		response = Response.status(Status.OK).entity(find == null).build();	
		
		return response;
	}
	
	@Operation(description = "사용자 권한 검색", responses = {
            @ApiResponse(responseCode = "200", description = "MatchedList"),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "UserPermission not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/permissions/{column}/matches")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response searchPermission(@Parameter(description = "Column name in UserPermission entity") @PathParam("column") String column, String[] searchValues) {
		
		Response response = null;		
		final String filter = "(*)["+UserPermission.DEFAULT_FILTER +"]";			
				
		Map<Object, List<UserPermission>> matchResult = authRightService.findMatchPermissions(column, searchValues);
		
		String filterJsonString = JsonUtil.getFilterJsonString(matchResult, filter);			
		
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		return response;
	}

	@Operation(description = "사용자 권한 등록", responses = {
            @ApiResponse(responseCode = "200", description = "UserPermission create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/permissions")
	@Permission("user/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insertAuthRight(@Context HttpHeaders header, UserPermission authRight, @Context UriInfo uriInfo) {
		
		Response response = null;				
		
		UserPermission inserted = authRightService.insert(authRight);
		
		String filterJsonString = JsonUtil.getFilterJsonString(inserted, UserPermission.DEFAULT_FILTER);		
		response = Response.status(Status.OK).entity(filterJsonString).build();
		
		return response;
	}

	@Operation(description = "사용자 권한 수정", responses = {
            @ApiResponse(responseCode = "200", description = "UserPermission update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "UserPermission not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/permissions")
	@Permission("user/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateAuthRight(@Context HttpHeaders header, UserPermission authRight) {		
		
		Response response = null;				
		
		UserPermission updated = authRightService.update(authRight);
		
		String filterJsonString = JsonUtil.getFilterJsonString(updated, UserPermission.DEFAULT_FILTER);		
		response = Response.status(Status.OK).entity(filterJsonString).build();				
		
		return response;
	}
	
	@Operation(description = "사용자 권한 다중 수정", responses = {
            @ApiResponse(responseCode = "200", description = "UserPermission update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "UserPermission not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/permissions")
	@Permission("user/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateAuthRights(@Context HttpServletRequest req, List<UserPermission> authRights) {		
		
		Response response = null;				
		List<UserPermission> result = authRightService.updateList(authRights);				
		
		String filterJsonString = JsonUtil.getFilterJsonString(result, UserPermission.DEFAULT_FILTER);		
		response = Response.status(Status.OK).entity(filterJsonString).build();				
		
		return response;
	}

	@Operation(description = "사용자 권한 다중 삭제(SEQ)", responses = {
            @ApiResponse(responseCode = "200", description = "UserPermission remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "404", description = "UserPermission not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/permissions/{userPermission_seq_list}")
	@Permission("user/permission/delete")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteAuthRights(@Context HttpHeaders header, @PathParam("userPermission_seq_list") String seqList) {	

		Response response;		
		
		List<Long> deleteSeqs = Arrays.asList(seqList.split(",")).stream().map(x -> Long.parseLong(x)).collect(Collectors.toList());				
		authRightService.deleteAllBySeqs(deleteSeqs);
		
		response = Response.status(Status.OK).build();
		
		return response;	
	}
	
	@Operation(description = "사용자 권한 다중 삭제(ID)", responses = {
            @ApiResponse(responseCode = "200", description = "UserPermission remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "404", description = "UserPermission not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/permissions/ids/{userPermission_id}")
	@Permission("user/permission/delete")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteAuthRightById(@Context HttpHeaders header, @PathParam("userPermission_id") String id) {
		
		Response response = null;			
		
		authRightService.deleteAllByIds(Arrays.asList(id.split(",")));
		
		response = Response.status(Status.OK).build();	
		return response;		
	}
	
	//================== 사용자 등급 관리(Level List) 관련 End =========================	
	
	//================== 사용자 등급 상세 관리(User Rights id & name) 관련 Start =========================
	@Operation(description = "사용자 등급 전체 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "UserLevel list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/levels")
	@Permission("user/level/read")
	public Response getAuthLevelsAll(@Context HttpHeaders header,  @Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		
		Response response= null;		
						
		String filterJsonString, filter = StringUtils.isBlank(searchParam.getFilter()) ? UserLevel.DEFAULT_FILTER : searchParam.getFilter();				
		ResultDataTable result;	
			
		LoginInfo loginInfo = LoginInfo.getLoginInfo(req);				
		
		result = authLevelService.findAll(searchParam, loginInfo);
		
		filterJsonString = JsonUtil.getFilterJsonString(result, filter);				
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return response;		
	}	

	
	@Operation(description = "사용자 등급 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "UserLevel."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/levels/{userLevel_id}")
	@Permission("user/level/read")
	public Response getAuthLevel(@Context HttpHeaders header,  @PathParam("userLevel_id") long id) {			
		
		Response response = null;				
//		UserLevel find = authLevelService.findOneById(id);
		UserLevel find = authLevelService.findOneBySeq(id);
		
		if(find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		String filterJsonString = JsonUtil.getFilterJsonString(find, UserLevel.DEFAULT_FILTER);				
		response = Response.status(Status.OK).entity(filterJsonString).build();				
		
		return response;
	}
	
	@Operation(description = "사용자 등급 중복검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/levels/ids/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response checkAuthLevelById(String idStr) {		
		
		Response response = null;				
			
		if (StringUtils.isBlank(idStr)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);				
		}
		
		if(!Pattern.matches("^[0-9]*$", idStr)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_INVALID_PARAMETER);
		}		
		
		Long id = Long.parseLong(idStr);	
		response =  Response.status(Status.OK).entity(authLevelService.isExist(id)).build();		
		
		return response;				
	}
		
	@Operation(description = "사용자 등급 등록", responses = {
            @ApiResponse(responseCode = "200", description = "UserLevel create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/levels")
	@Permission("user/level/write")
	@Consumes({MediaType.APPLICATION_JSON })
	@Produces({MediaType.APPLICATION_JSON})
	public Response insertAuthLevel(@Context HttpHeaders header,  UserLevel authLevel, @Context UriInfo uriInfo) {
		
		Response response = null;          	
    	
    	UserLevel inserted = authLevelService.insert(authLevel);
    	
    	String filterJsonString = JsonUtil.getFilterJsonString(inserted, UserLevel.DEFAULT_FILTER);			 
    	response = Response.status(Status.OK).entity(filterJsonString).build();		
	    
	    return response;   
	}
	
	@Operation(description = "사용자 등급 검색", responses = {
            @ApiResponse(responseCode = "200", description = "MatchedList"),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "UserLevel not found."), 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/levels/{column}/matches")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response searchLevel(@Parameter(description = "Column name in UserLevel entity") @PathParam("column") String column, String[] searchValues) {
		
		Response response = null;		
		final String filter = "(*)["+UserLevel.DEFAULT_FILTER +"]";				
				
		Map<Object, List<UserLevel>> matchResult = authLevelService.findMatched(column, searchValues);
		
		String filterJsonString = JsonUtil.getFilterJsonString(matchResult, filter);			
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}
	
	@Operation(description = "사용자 등록", responses = {
            @ApiResponse(responseCode = "200", description = "UserLevel create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST	
	@Path("/register")
	@Consumes({MediaType.APPLICATION_JSON })
	@Produces({MediaType.APPLICATION_JSON})
	public Response createUser(User user, @Context UriInfo uriInfo,@Context HttpServletRequest req) {		
		
		Response response = null;	
		
		User inserted = userService.insert(user, LoginInfo.getLoginInfo(req));

		String filterJsonString = JsonUtil.getFilterJsonString(inserted, User.DEFAULT_FILTER);	
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return response;
	}	

	
	@Operation(description = "사용자 등급 수정", responses = {
            @ApiResponse(responseCode = "200", description = "UserLevel update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT	
	@Path("/levels")
	@Permission("user/level/write")
	@Consumes({ MediaType.APPLICATION_JSON})
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateAuthLevel(@Context HttpHeaders header, UserLevel authLevel, @Context HttpServletRequest req)	{	
		
		Response response = null;					  
		
		LoginInfo loginInfo = LoginInfo.getLoginInfo(req);		
		UserLevel updated = authLevelService.update(authLevel, loginInfo);
		
		String filterJsonString = JsonUtil.getFilterJsonString(updated, UserLevel.DEFAULT_FILTER);	
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;		
	}
	
	@Operation(description = "사용자 등급 다중 수정", responses = {
            @ApiResponse(responseCode = "200", description = "Success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),  
            @ApiResponse(responseCode = "404", description = "Target not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/levels")
	@Permission("user/level/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateAuthLevels(@Context HttpServletRequest req, List<UserLevel> authLevels) {		
		
		Response response = null;					
			
		List<UserLevel> result = authLevelService.updateList(authLevels);				
		
		String filterJsonString = JsonUtil.getFilterJsonString(result, UserLevel.DEFAULT_FILTER);		
		response = Response.status(Status.OK).entity(filterJsonString).build();			
		
		return response;
	}
	
	@Operation(description = "사용자 등급 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "UserLevel remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/levels/{userLevel_id_list}")
	@Permission("user/level/delete")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON})
	public Response deleteAuthLevels(@Context HttpHeaders header,@PathParam("userLevel_id_list") String idList) {
		
		Response response= null;				
		
		String[] tempAuthLevels = idList.split(",");			
		
		List<Long> arrayAuthLevels = Arrays.asList(tempAuthLevels).stream().map(x -> Long.parseLong(x)).collect(Collectors.toList());	
		authLevelService.delete(arrayAuthLevels);
		
		response = Response.status(Status.OK).build();		
		return response;		
	}
	//================== 사용자 등급 상세 관리(User Rights id & name) 관련 End =========================	
	private void printSessionInfo(HttpSession session) {
		if(session != null) {
			LOG.info("Max Sesstion Timeout : {}", session.getMaxInactiveInterval());
			LOG.info("Session : {} / {}", format.format(new Date(session.getCreationTime())), format.format(new Date(session.getLastAccessedTime())));
		}		
	}
}