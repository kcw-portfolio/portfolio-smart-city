package org.eclipse.dex.server.demo.controllers;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.db.models.UserActivateHistories;
import org.eclipse.dex.server.demo.services.UserActivateHistoriesService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "User Auth Histories")
@Path("/users/actives/histories")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class UserActivateHistoriesController {
	
	UserActivateHistoriesService historyService = new UserActivateHistoriesService();
	
//	@Inject
//	public UserActivateHistoriesController(UserActivateHistoriesService historyService) {
//		this.historyService = historyService;		
//	}
	
	@Operation(description = "사용자 접속 이력 조회", responses = {
            @ApiResponse(responseCode = "200", description = "User connection list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})

    @GET
//    @Permission("user/account/read")
    @Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
    @Produces({MediaType.APPLICATION_JSON})
    public Response findAllForm(@Context HttpServletRequest req) {

        Response response;

        SearchParam searchParam = null;

        String filter = UserActivateHistories.DEFAULT_FILTER;

        Object result;
        String filterJsonString;

        try {

            if (req.getParameterMap().size() > 0) {
                searchParam = new SearchParam(req, null);
            }

            if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
                filter = searchParam.getFilter();
            }

            result = historyService.findHistoryAll(searchParam);

            filterJsonString = JsonUtil.getFilterJsonString(result, filter);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }
        return response;
    }
	
//	todo : 접속기록 삭제 기능(관리자 직접 삭제, 스케쥴러)

}
