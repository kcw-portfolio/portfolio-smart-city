package org.eclipse.dex.server.demo.controllers;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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

import org.eclipse.dex.server.demo.db.models.Firmware;
import org.eclipse.dex.server.demo.services.FirmwareService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Firmware")
@Path("/lwm2m/firmwares")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class FirmwareController {

	private static final Logger LOG = LoggerFactory.getLogger(FirmwareController.class);
	
	private FirmwareService service;	
	
	@Inject
	public FirmwareController(FirmwareService service) {	
		this.service = service;		
	}
	
	@Operation(description = "펌웨어 전체 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Firmware list."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET	
	@Produces({ MediaType.APPLICATION_JSON})
	public Response getFirmwares( @Context HttpServletRequest req, @BeanParam SearchParam searchParam)
	{
		Response response = null;           
        String filter = null;   
    	
    	ResultDataTable result = service.findAll(searchParam);	    	

		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {            
            filter = searchParam.getFilter();          
        }	
		
		String filterJsonString = JsonUtil.getFilterJsonString(result, filter != null ? filter : Firmware.DEFAULT_FILTER);		
		response =  Response.status(Status.OK).entity(filterJsonString).build();		
	    
	    return response;
	}
	
	@Operation(description = "펌웨어 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Firmware."),
            @ApiResponse(responseCode = "404", description = "Firmware not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{firmware_seq}")	
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByDeviceID(@PathParam("firmware_seq") long seq) {		
	
		Response rtnResponse = null;		
			
		Firmware find = service.findOneBySeq(seq);			
		String filterJsonString = JsonUtil.getFilterJsonString(find, Firmware.DEFAULT_FILTER);					
		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();
		
		return rtnResponse;
	}
	
	@Operation(description = "펌웨어 등록", responses = {
            @ApiResponse(responseCode = "200", description = "Firmware create success.", content = @Content(schema = @Schema(implementation = Firmware.class))),
            @ApiResponse(responseCode = "404", description = "Firmware not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST	
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insert(Firmware firmware, @Context HttpServletRequest req) {		
		
		Response response = null;				
			
		Firmware inserted = service.insert(firmware);	
		
		String filterJsonString = JsonUtil.getFilterJsonString(inserted, Firmware.DEFAULT_FILTER);		
		response = Response.status(Status.OK).entity(filterJsonString).build();			

		return response;
	}	
	
	@Operation(description = "펌웨어 수정", hidden = true, responses = {
            @ApiResponse(responseCode = "200", description = "Firmware create success.", content = @Content(schema = @Schema(implementation = Firmware.class))),
            @ApiResponse(responseCode = "404", description = "Firmware not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT	
	@Path("/{firmware_seq}")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response update(Firmware firmware, @PathParam("firmware_seq") long seq, @Context HttpServletRequest req) {		
		
		Response response = null;				
			
		firmware.setSeq(seq);
		
		Firmware inserted = service.update(firmware);			
		
		String filterJsonString = JsonUtil.getFilterJsonString(inserted, Firmware.DEFAULT_FILTER);		
		response = Response.status(Status.OK).entity(filterJsonString).build();			

		return response;
	}
	
	@Operation(description = "펌웨어 다중 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "Firmware remove success."),
            @ApiResponse(responseCode = "404", description = "Firmware not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/{firmware_seq_list}")	
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteDevices(@PathParam("firmware_seq_list") String list, @Context HttpServletRequest req) {		
	
		Response response = null;			
				
		List<Long> seqList = Arrays.asList(list.split(",")).stream().map(x -> Long.parseLong(x)).collect(Collectors.toList());		
		service.delete(seqList);			
		response = Response.status(Status.OK).build();			
		
		return response;
	}

}
