package org.eclipse.dex.server.demo.controllers;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.services.TemporaryFileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Temporary File")
@Path("/filetemporary")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TemporaryFileController {

	private static final Logger LOG = LoggerFactory.getLogger(TemporaryFileController.class);	
	private TemporaryFileService service;
	
	
	@Inject
	public TemporaryFileController(TemporaryFileService service) {
		this.service = service;		
	}
	
	@Operation(description = "기간내 모든 임시파일 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "TemporaryFile remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/period")
	public Response deleteFileTemporaryPeriod(@QueryParam("start") String sd, @QueryParam("end") String ed) {			
		Response response = null;		
		
		LOG.info("sd : " + sd +", ed : " + ed);
				
		service.deleteFileTemporaryPeriod(sd, ed);
		response = Response.status(Status.OK).build();	
		
		return response;
	}
	
}
