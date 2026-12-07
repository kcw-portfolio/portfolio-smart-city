package org.eclipse.dex.server.demo.smartcity.base.controllers;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.smartcity.base.services.StatisticsService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "statistics")
@Path("/statistics")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class StatisticsController {
	
	private static final Logger LOG = LoggerFactory.getLogger(StatisticsController.class);

	StatisticsService statisticsService;

	@Inject
	public StatisticsController(StatisticsService statisticsService) {
		this.statisticsService = statisticsService;
	}
	
	@Operation(description = "전체 통계 조회", responses = { @ApiResponse(responseCode = "200", description = "All list."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
//	@Permission("user/account/read")
	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findStatistics(@Context HttpServletRequest req) {
		Response response;

		SearchParam searchParam = null;
		
		HttpSession session = req.getSession();
		User user = (User) session.getAttribute("LOGIN");

		try {

			if (req.getParameterMap().size() > 0) {
				searchParam = new SearchParam(req, null);
			}

			JSONObject find = StatisticsService.findStatistics(searchParam, user);

			response = Response.status(Response.Status.OK).entity(find).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

}
