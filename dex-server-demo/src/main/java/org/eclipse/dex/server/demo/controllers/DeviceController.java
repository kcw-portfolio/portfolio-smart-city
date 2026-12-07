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
import org.eclipse.dex.server.demo.db.HibRegistrationStore;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.enums.RegType;
import org.eclipse.dex.server.demo.services.DeviceService;
import org.eclipse.dex.server.demo.services.HierarchyItemService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Device")
@Path("/lwm2m/devices")
public class DeviceController {

	private static final Logger LOG = LoggerFactory.getLogger(DeviceController.class);

	@Inject
	HibRegistrationStore registrationStore;		
	
	DeviceService dService;
	HierarchyItemService hService = new HierarchyItemService();

	@Inject
	public DeviceController(DeviceService dService, HierarchyItemService hService) {	
		this.dService = dService;
		this.hService = hService;
	}	
	
	@Operation(description = "전체 디바이스 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Device list."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),          
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET	
	@Produces({ MediaType.APPLICATION_JSON})
	public Response getDevice( @Context HttpServletRequest req, @BeanParam SearchParam searchParam)
	{
		Response response = null;				  
      
        String filter = searchParam.getFilter() == null ? Device.DEFAULT_FILTER : searchParam.getFilter();
        String filterJsonString;
        
        Object result;  	        	           
            
        if(searchParam != null && searchParam.getFlatted() != null) {          
        	result = dService.findAll(searchParam);
		}else if (searchParam != null && searchParam.getNested() != null){			
			filter = "seq,parent,depth,name,arrange,children,items,updated,inserted";		
			String[] splited = searchParam.getNested().split(":");            	
        	result = hService.findOneWithItemBySeq(splited[0], Long.parseLong(splited[1]), Device.class, LoginInfo.getLoginInfo(req));    
		}else {
			result = dService.findAll(searchParam);
		}	    	
    	
        filterJsonString = JsonUtil.getFilterJsonString(result, filter); 
    	response =  Response.status(Status.OK).entity(filterJsonString).build();		
	    
	    return response;
	}

	@Operation(description = "디바이스 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Device."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "Device not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{idOrSeq}")
	@Permission("lwm2m/device/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByDeviceID(@Parameter(description = "{ device_id | device_seq }") @PathParam("idOrSeq") String idOrSeq) {
		
		Long seq = null;	
		String id = null;	
	
		Response rtnResponse = null;			
		
		if(StringUtils.isNumeric(idOrSeq)) {
			seq = Long.parseLong(idOrSeq);
		}else {
			id = idOrSeq;
		}
		
		String filterJsonString = JsonUtil.getFilterJsonString(
				seq != null ? dService.findOneBySeq(seq) : dService.findOneById(id),
						Device.DEFAULT_FILTER);
					
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	

		return rtnResponse;
	}	
	
	@Operation(description = "계층아이템에 속하는 전체 디바이스 목록 조회(nested)", responses = {
            @ApiResponse(responseCode = "200", description = "Device list in HierarchyItem."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "{ HierarcyGroup or HierarchyItem } not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{hierarchy_group_id}/nested/{hierarchy_item_seq}")	
	@Produces({ MediaType.APPLICATION_JSON})
	public Response getDeviceInHierarchyItem( @Context HttpServletRequest req, @PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_item_seq") long seq)
	{		
		Response response = null;
		
		String filter = "seq,parent,depth,name,arrange,children,items,updated,inserted";		  
	    	
    	Object hierarchyItemWithDevice = hService.findOneWithItemBySeq(id, seq, Device.class, LoginInfo.getLoginInfo(req));

		String filterJsonString = JsonUtil.getFilterJsonString(hierarchyItemWithDevice, filter);		
		
    	response = Response.status(Status.OK).entity(filterJsonString).build();	
	    
	    return response;
	}	
	
	@Operation(description = "디바이스 중복검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad Request."),          
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/ids/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response checkDeviceById(@Parameter(description = "endpoint") String id) {
		
		Response response = null;							
			
		Device find = dService.findOneById(id);	
		
		response = Response.status(Status.OK).entity(find == null).build();	
		
		return response;
	}

	@Operation(description = "디바이스 등록", responses = {
            @ApiResponse(responseCode = "200", description = "Device create successful."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "HierarchyItem not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})	
	@POST
	@Permission("lwm2m/device/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insert(Device device, @Context UriInfo uriInfo, @Context HttpServletRequest req) {		
		
		Response rtnResponse = null;		
		
		Device inserted = dService.insertFromWeb(device, LoginInfo.getLoginInfo(req));
		
		String filterJsonString = JsonUtil.getFilterJsonString(inserted, Device.DEFAULT_FILTER);
		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		

		return rtnResponse;
	}

	@Operation(description = "디바이스 업데이트", responses = {
            @ApiResponse(responseCode = "200", description = "Device update successful."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "Device not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Permission("lwm2m/device/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateDeviceByDeviceID(Device device, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;		
			
		device.setRegType(RegType.WEB);		
		
		Device updated = dService.updateFromWeb(device, LoginInfo.getLoginInfo(req));
		
		String filterJsonString = JsonUtil.getFilterJsonString(updated, Device.DEFAULT_FILTER);		
		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return rtnResponse;
	}

	@Operation(description = "다중 디바이스 업데이트", responses = {
            @ApiResponse(responseCode = "200", description = "Device update successful."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "Device not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})	
	@PATCH
	@Permission("lwm2m/device/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateList(List<Device> deviceList, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;		
		
		List<Device> updatedList = dService.updateListFromWeb(deviceList, LoginInfo.getLoginInfo(req));
		
		String filterJsonString = JsonUtil.getFilterJsonString(updatedList, Device.DEFAULT_FILTER);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();			
		
		return rtnResponse;
	}
	
	@Operation(description = "다중 디바이스 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "Device remove successful."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "Device not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/{device_seq_list}")
	@Permission("lwm2m/device/delete")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteDevices(@PathParam("device_seq_list") String deviceSeqList, @Context HttpServletRequest req) {		
		
		Response response = null;			
			
		List<Long> seqList = Arrays.asList(deviceSeqList.split(",")).stream().map(x -> Long.parseLong(x)).collect(Collectors.toList());						
		dService.deleteDevices(seqList, LoginInfo.getLoginInfo(req));			

		response = Response.status(Status.OK).build();			
		
		return response;
	}
	
	@Operation(description = "디바이스 검색", responses = {
            @ApiResponse(responseCode = "200", description = "Matched result."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "Device not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{column}/matches")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })	
	public Response attach(@Parameter(description = "Column name in Device entity") @PathParam("column") String column, String[] obj) {		
				
		Response rtnResponse = null;
		final String filter = "(*)["+Device.DEFAULT_FILTER +"]";				
			
		Map<Object, List<Device>> result = dService.findMatchDevices(column, obj);
		 
		String filterJsonString = JsonUtil.getFilterJsonString(result, filter);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return rtnResponse;
	}

}
