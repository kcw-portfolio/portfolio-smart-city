package org.eclipse.dex.server.demo.controllers;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import javax.ws.rs.core.UriInfo;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.eclipse.dex.server.demo.services.ObjectDefinitionService;
import org.eclipse.dex.server.demo.services.ResourceDefinitionService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "LwM2M Resource Definition")
@Path("/lwm2m/defines")
public class DefineController {

	private static final Logger LOG = LoggerFactory.getLogger(DefineController.class);

	ObjectDefinitionService objectService;
	ResourceDefinitionService resourceService;
	
	@Inject
	public DefineController(ObjectDefinitionService objectService, ResourceDefinitionService resourceService) {	
		this.objectService = objectService;
		this.resourceService = resourceService;
	}
	
	@Operation(description = "전체 오브젝트 정의 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects")
	@Permission("lwm2m/define/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findObjectList(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
	
		String filterJsonString, filter = StringUtils.isBlank(searchParam.getFilter()) ? ObjectDefinition.DEFAULT_FILTER : searchParam.getFilter();	
		Response response;
			
		filterJsonString = JsonUtil.getFilterJsonString(objectService.findAll(searchParam), filter);		
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}

	@Operation(description = "오브젝트 정의 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition."),
            @ApiResponse(responseCode = "400", description = "Bad request."),       
            @ApiResponse(responseCode = "404", description = "ObjectDefinition not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/{object_id}")
	@Permission("lwm2m/define/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByObjectID(@PathParam("object_id") Integer id) {	
		
		Response response;			
		
		Object object = objectService.findOneByObjectID(id);	
		
		String filterJsonString = JsonUtil.getFilterJsonString(object, ObjectDefinition.DEFAULT_FILTER);					
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return response;
	}

	@Operation(description = "오브젝트 정의 중복 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),                  
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/idcheck/{object_id}")
	@Permission("lwm2m/define/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response objectIDCheck(@PathParam("object_id") Integer id) {

		Response response;				
			
		ObjectDefinition object = objectService.findOneByObjectID(id);
		response = Response.status(Status.OK).entity(object != null ? false : true).build();	
		
		return response;
	}

	@Operation(description = "리소스 정의 전체 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ResourceDefinition list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                  
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/resources")
	@Permission("lwm2m/define/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findResourceList(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {		
		
		String filterJsonString, filter = StringUtils.isBlank(searchParam.getFilter()) ? ResourceDefinition.DEFAULT_FILTER : searchParam.getFilter();				
		Response response;
		
		if(searchParam.getSort() == null) {
			Map<String, String> defaultSort = new LinkedHashMap<String, String>();
			defaultSort.put("id", "asc");
			
			searchParam.setSort(defaultSort);
		}			

		filterJsonString = JsonUtil.getFilterJsonString(resourceService.findAll(searchParam), filter);			
		response = Response.status(Status.OK).entity(filterJsonString).build();				
		
		return response;
	}

	@Operation(description = "오브젝트 전체 리소스 정의 조회", responses = {
            @ApiResponse(responseCode = "200", description = "All ResourceDefinition in Object."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "404", description = "ObjectDefinition not found."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/{object_id}/resources")
	@Permission("lwm2m/define/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findResoucesByObjectID(@PathParam("object_id") int objectId, @Context HttpServletRequest req, @BeanParam SearchParam searchParam) {		
		
		String filterJsonString, filter = StringUtils.isBlank(searchParam.getFilter()) ? ResourceDefinition.DEFAULT_FILTER : searchParam.getFilter();	
		Response response;			

		if(searchParam.getSort() == null) {
			Map<String, String> defaultSort = new LinkedHashMap<String, String>();
			defaultSort.put("id", "asc");
			
			searchParam.setSort(defaultSort);
		}	
		
		filterJsonString = JsonUtil.getFilterJsonString(resourceService.findAll(objectId, searchParam), filter);		
		
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}

	@Operation(description = "개별 리소스 정의 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ResourceDefinition."),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "404", description = "{ ObjectDefinition | ResourceDefinition } not found."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/{object_id}/resources/{resource_id}")
	@Permission("lwm2m/define/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByfindOneByObjectIDNResourceID(@PathParam("object_id") Integer objectId,
			@PathParam("resource_id") Integer id) {		
	
		Response response;			
			
		String filterJsonString = JsonUtil.getFilterJsonString(resourceService.findOneByObjectIdAndResourceId(objectId, id), ResourceDefinition.DEFAULT_FILTER);			
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}

	@Operation(description = "리소스 정의 중복 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),        
            @ApiResponse(responseCode = "404", description = "Object not found."),        
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/{object_id}/resources/idcheck/{resource_id}")
	@Permission("lwm2m/define/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response resourceIDCheck(@PathParam("object_id") Integer objectId, @PathParam("resource_id") Integer id) {

		Response response;		
		
		ResourceDefinition resource = resourceService.findOneByObjectIdAndResourceId(objectId, id);	
		response = Response.status(Status.OK).entity(resource != null ? false : true).build();	
		
		return response;
	}

	@Operation(description = "오브젝트 정의 등록", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                 
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/objects")
	@Permission("lwm2m/define/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insert(ObjectDefinition object, @Context UriInfo uriInfo) {
		
		Response rtnResponse = null;
		String filterJsonString;		
			
		ObjectDefinition inserted = objectService.insert(object);			
		
		filterJsonString = JsonUtil.getFilterJsonString(inserted, ObjectDefinition.DEFAULT_FILTER);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();					
		
		return rtnResponse;
	}

	@Operation(description = "리소스 정의 등록", responses = {
            @ApiResponse(responseCode = "200", description = "ResourceDefinition create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),          
            @ApiResponse(responseCode = "404", description = "ObjectDefinition not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/objects/{object_id}/resources")
	@Permission("lwm2m/define/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insert(ResourceDefinition resource, @PathParam("object_id") int objectId, @Context UriInfo uriInfo) {
		
		Response rtnResponse = null;		
		String filterJsonString;				
		
		ResourceDefinition updatedResource = resourceService.insert(objectId, resource);
		filterJsonString = JsonUtil.getFilterJsonString(updatedResource, ResourceDefinition.DEFAULT_FILTER);			
		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return rtnResponse;
	}

	@Operation(description = "오브젝트 정의 수정", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),     
            @ApiResponse(responseCode = "404", description = "ObjectDefinition not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/objects")
	@Permission("lwm2m/define/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateObjectByObjectID(ObjectDefinition object) {
		
		String filterJsonString;
		Response rtnResponse = null;		
			
		ObjectDefinition updatedObject = objectService.update(object);
		filterJsonString = JsonUtil.getFilterJsonString(updatedObject, ObjectDefinition.DEFAULT_FILTER);					
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return rtnResponse;
	}

	@Operation(description = "리소스 정의 수정", responses = {
            @ApiResponse(responseCode = "200", description = "ResourceDefinition update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),      
            @ApiResponse(responseCode = "404", description = "{ ObjectDefinition | ResourceDefinition } not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/objects/{object_id}/resources")
	@Permission("lwm2m/define/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateResourceByResourceID(ResourceDefinition resource,  @PathParam("object_id") int objectId, @Context UriInfo uriInfo) {
		
		Response rtnResponse = null;		
		String filterJsonString;	
			
		ResourceDefinition updatedResource = resourceService.update(objectId, resource);			
		filterJsonString = JsonUtil.getFilterJsonString(updatedResource, ResourceDefinition.DEFAULT_FILTER);	
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();				
		
		return rtnResponse;
	}
	
	@Operation(description = "오브젝트 정의 검색", responses = {
            @ApiResponse(responseCode = "200", description = "Matched result."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "ObjectDefinition not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/objects/{column}/matches")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })	
	public Response findObjectDefinition(@Parameter(description = "Column name in ObjectDefinition entity") @PathParam("column") String column, String[] obj) {		
				
		Response rtnResponse = null;
		final String filter = "(*)["+ObjectDefinition.DEFAULT_FILTER +"]";			
			
		Map<Object, List<ObjectDefinition>> result = objectService.findMatchObjectDefinitions(column, obj);
		 
		String filterJsonString = JsonUtil.getFilterJsonString(result, filter);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return rtnResponse;
	}
	
	@Operation(description = "리소스 정의 검색", responses = {
            @ApiResponse(responseCode = "200", description = "Matched result."),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "ResourceDefinition not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/objects/{object_id}/resources/{column}/matches")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })	
	public Response findResourceDefinition(@Parameter(description = "Column name in ResourceDefinition entity") @PathParam("column") String column, String[] obj) {		
				
		Response rtnResponse = null;
		final String filter = "(*)["+ResourceDefinition.DEFAULT_FILTER +"]";				
			
		Map<Object, List<ResourceDefinition>> result = resourceService.findMatchResourceDefinitions(column, obj);
		 
		String filterJsonString = JsonUtil.getFilterJsonString(result, filter);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return rtnResponse;
	}

	@Operation(description = "오브젝트 정의 다중 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition delete success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),      
            @ApiResponse(responseCode = "404", description = "ObjectDefinition not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/objects/{object_id_list}")
	@Permission("lwm2m/define/delete")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteObjects(@PathParam("object_id_list") String objectlist) {	
		
		Response response;		
		
		String[] arrayObjects = objectlist.split(",");
		List<Integer> objectIds = Arrays.asList(arrayObjects).stream().map(x -> Integer.parseInt(x)).collect(Collectors.toList());				
		
		objectService.deleteObjects(objectIds);
		
		response = Response.status(Status.OK).build();	
		
		return response;		
	}

	@Operation(description = "리소스 정의 다중 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "ResourceDefinition delete success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),      
            @ApiResponse(responseCode = "404", description = "{ Object | Resource } not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/objects/{object_id}/resources/{resource_id_list}")
	@Permission("lwm2m/define/delete")
	public Response deleteResource(@PathParam("object_id") int objectId, @PathParam("resource_id_list") String resourcelist) {		
		
		Response rtnResponse = null;		
		
		String[] arrayResources = resourcelist.split(",");
		List<Integer> resourceIds = Arrays.asList(arrayResources).stream().map(x -> Integer.parseInt(x)).collect(Collectors.toList());		
		
		resourceService.deleteResources(objectId, resourceIds);
		rtnResponse = Response.status(Status.OK).build();		
		
		return rtnResponse;		
	}
}
