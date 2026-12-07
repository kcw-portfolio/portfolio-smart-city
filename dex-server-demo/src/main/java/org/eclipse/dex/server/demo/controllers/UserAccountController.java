package org.eclipse.dex.server.demo.controllers;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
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
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.HierarchyItemService;
import org.eclipse.dex.server.demo.services.TrackerService;
import org.eclipse.dex.server.demo.services.UserService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "User")
@Path("/users/accounts")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class UserAccountController {

	private static final Logger LOG = LoggerFactory.getLogger(UserAccountController.class);

	UserService uService;
	HierarchyItemService iService;
	TrackerService tService;

	@Inject
	public UserAccountController(UserService uService, HierarchyItemService iService, TrackerService tService) {
		this.uService = uService;
		this.iService = iService;
		this.tService = tService;
	}

	@Operation(description = "전체 사용자 목록 조회", responses = { @ApiResponse(responseCode = "200", description = "User list."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "Tracker not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Permission("user/account/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response getUserList(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {

		Response response = null;

		String filterJsonString, filter = StringUtils.isBlank(searchParam.getFilter()) ? User.DEFAULT_FILTER : searchParam.getFilter();
		Object result;

		LoginInfo loginInfo = LoginInfo.getLoginInfo(req);

		if (searchParam != null && searchParam.getFlatted() != null) {
			result = uService.findAll(searchParam, loginInfo);
		} else if (searchParam != null && searchParam.getNested() != null) {
			filter = "seq,parent,depth,name,arrange,children,items,updated,inserted";
			String[] splited = searchParam.getNested().split(":");
			result = iService.findOneWithItemBySeq(splited[0], splited.length == 1 ? null : Long.parseLong(splited[1]), User.class, LoginInfo.getLoginInfo(req));
		} else {
			result = uService.findAll(searchParam, loginInfo);
		}

		filterJsonString = JsonUtil.getFilterJsonString(result, filter);
		response = Response.status(Status.OK).entity(filterJsonString).build();

		return response;
	}

	@Operation(description = "사용자 개별 조회", responses = { @ApiResponse(responseCode = "200", description = "User."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "User not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/{user_seq}")
	@Permission(value = "user/account/read", allow_self = true)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByUserSeq(@Context HttpServletRequest req, @PathParam("user_seq") Long seq) {
		Response response = null;
		String filter = User.DEFAULT_FILTER;

		User find = uService.findOneBySeq(seq, LoginInfo.getLoginInfo(req));

		if (find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}

		//		ModelMapper mapper = ModelMapperUtils.getModelMapper();
		//
		//		UserDto user = mapper.map(find, UserDto.class);
		//
		//		user.setPermissions(find.getPermissions());

		String filteredJsonString = JsonUtil.getFilterJsonString(find, filter);
		response = Response.status(Status.OK).entity(filteredJsonString).build();

		return response;
	}

	@Operation(description = "사용자 개별 조회", responses = { @ApiResponse(responseCode = "200", description = "User."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "User not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/ids/{user_id}")
	@Permission("user/account/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByUserID(@Context HttpServletRequest req, @PathParam("user_id") String id) {
		Response response = null;
		String filter = User.DEFAULT_FILTER;

		User find = uService.findOneById(id, LoginInfo.getLoginInfo(req));
		String filteredJsonString = JsonUtil.getFilterJsonString(find, filter);

		response = Response.status(Status.OK).entity(filteredJsonString).build();
		return response;
	}

	@Operation(description = "계층 아이템의 전체 사용자 목록 조회(nested)", responses = { @ApiResponse(responseCode = "200", description = "User list in HierarchyItem."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "User not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/{hierarchy_group_id}/hierarchy/nested/{hierarchy_item_seq}")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response getUsersByHierarchyItem(@Context HttpServletRequest req, @PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_item_seq") long seq) {
		Response response = null;
		String filter = "seq,parent,depth,name,arrange,children,items,updated,inserted";

		Object hierarchyItemWithUser = iService.findOneWithItemBySeq(id, seq, User.class, LoginInfo.getLoginInfo(req));

		String filterJsonString = JsonUtil.getFilterJsonString(hierarchyItemWithUser, filter);
		response = Response.status(Status.OK).entity(filterJsonString).build();

		return response;
	}

	@Operation(description = "사용자 아이디 중복 검사", responses = { @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
	@Path("/ids/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response checkUserById(@Parameter(description = "User Id") String id) {

		Response response = null;

		User find = uService.findOneById(id, null);

		response = Response.status(Status.OK).entity(find == null).build();
		return response;
	}

	@Operation(description = "사용자 이메일 중복 검사", responses = { @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
	@Path("/emails/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response checkUserByEmail(String email) {

		Response response = null;

		User find = uService.findOneByEmail(email);
		response = Response.status(Status.OK).entity(find == null).build();

		return response;
	}

	@Operation(description = "사용자 등록", responses = { @ApiResponse(responseCode = "200", description = "User create success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
	@Permission("user/account/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insert(User user, @Context UriInfo uriInfo, @Context HttpServletRequest req) {

		Response response = null;

		//		ModelMapper mapper = ModelMapperUtils.getModelMapper();
		//
		//		User user = mapper.map(userDto, User.class);
		//
		//		user.setPermissions(userDto.getPermissions());

		User inserted = uService.insert(user, LoginInfo.getLoginInfo(req));
//		UserDto inserted = uService.insert(user, LoginInfo.getLoginInfo(req));

		String filterJsonString = JsonUtil.getFilterJsonString(inserted, User.DEFAULT_FILTER);
		response = Response.status(Status.OK).entity(filterJsonString).build();

		return response;
	}

	@Operation(description = "사용자 수정", responses = { @ApiResponse(responseCode = "200", description = "User update success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@PUT
	@Permission(value = "user/account/write", allow_self = true, need_passwd_check = true)
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateUserByUserID(User user, @Context HttpServletRequest req) {
		Response response = null;
		String filter = User.DEFAULT_FILTER;

//		ModelMapper mapper = ModelMapperUtils.getModelMapper();
//
//		User user = mapper.map(userDto, User.class);
//
//		user.setPermissions(userDto.getPermissions());

		User updated = uService.update(user, LoginInfo.getLoginInfo(req));

		String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);
		response = Response.status(Status.OK).entity(filterJsonString).build();

		return response;
	}

	@Operation(description = "사용자 다중 수정", responses = { @ApiResponse(responseCode = "200", description = "Success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "Target not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@PATCH
	@Permission(value = "user/account/write", allow_self = true, need_passwd_check = true)
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateUsers(@Context HttpServletRequest req, List<User> userList) {

		Response response = null;

		List<User> result = uService.updateList(userList, LoginInfo.getLoginInfo(req));

		String filterJsonString = JsonUtil.getFilterJsonString(result, User.DEFAULT_FILTER);
		response = Response.status(Status.OK).entity(filterJsonString).build();

		return response;
	}

	@Operation(description = "사용자 패스워드 수정", responses = { @ApiResponse(responseCode = "200", description = "UserPasswd update success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@PATCH
	@Path("/{user_seq}")
	@Permission(value = "user/account/write", allow_self = true, need_passwd_check = true)
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateUserPasswrodByUserSeq(@PathParam("user_seq") long seq, Map<String, String> patchMsg, @Context HttpServletRequest req) {
		Response response = null;
		String filter = User.DEFAULT_FILTER;

		LoginInfo loginInfo = LoginInfo.getLoginInfo(req);

		User updateUser = new User();
		updateUser.setSeq(seq);
		updateUser.setPassword(patchMsg.get("newPassword"));

		User passwdUpdatedUser = uService.update(updateUser, loginInfo);

		//		if(loginInfo.getUserSeq() != null) {
		//			req.getSession(false).setAttribute("LOGIN", uService.findOneBySeq(seq, null));
		//		}	

		String filterJsonString = JsonUtil.getFilterJsonString(passwdUpdatedUser, filter);
		response = Response.status(Status.OK).entity(filterJsonString).build();

		return response;
	}

	@Operation(description = "다중 사용자 삭제", responses = { @ApiResponse(responseCode = "200", description = "User remove success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "User not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@DELETE
	@Path("/{user_seq_list}")
	@Permission("user/account/delete")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteUsers(@PathParam("user_seq_list") String userlist, @Context HttpServletRequest req) {

		Response response = null;
		List<Long> seqList = Arrays.asList(userlist.split(",")).stream().map(x -> Long.parseLong(x)).collect(Collectors.toList());

		uService.deleteUsers(seqList, LoginInfo.getLoginInfo(req));
		response = Response.status(Status.OK).build();

		return response;
	}

}