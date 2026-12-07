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
import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.db.models.ObjectPermission;
import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.eclipse.dex.server.demo.db.models.ResourcePermission;
import org.eclipse.dex.server.demo.services.ObjectAuthService;
import org.eclipse.dex.server.demo.services.ObjectDefinitionService;
import org.eclipse.dex.server.demo.services.ResourceAuthService;
import org.eclipse.dex.server.demo.services.ResourceDefinitionService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "LwM2M Resource Auth")
@Path("/lwm2m/access-levels")
public class DefineProtectedController {
		
	private static final Logger LOG = LoggerFactory.getLogger(DefineProtectedController.class);
	
	ObjectDefinitionService objectService;
	ResourceDefinitionService resourceService;
	ObjectAuthService objectAuthService;
	ResourceAuthService resourceAuthService;

	
	@Inject
	public DefineProtectedController(ObjectDefinitionService objectService, ResourceDefinitionService resourceService,
			ObjectAuthService objectAuthService, ResourceAuthService resourceAuthService) {
		this.objectService = objectService;		
		this.resourceService = resourceService;
		this.objectAuthService = objectAuthService;
		this.resourceAuthService = resourceAuthService;
	}
	
	@Operation(description = "오브젝트 정의 조회(+Permission)", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects")
	@Permission("lwm2m/permission/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findObjectList(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {		
		
		Response response;		
		String filter = null;
		
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {			
			filter = searchParam.getFilter();
		}						
		
		ResultDataTable result = objectService.findAll(searchParam);
		
		List<ObjectDefinition> rawData = (List<ObjectDefinition>) result.getData();
		List<Integer> ids = rawData.stream().map(x -> x.getId()).collect(Collectors.toList());
		List<ObjectPermission> permissions = (List<ObjectPermission>) objectAuthService.findAllbyIdIn(ids).getData();
		
		for(ObjectDefinition o : rawData) {
			for(ObjectPermission p : permissions) {
				if(o.getId() == p.getId()) {
					o.setPermissions(p);
					break;
				}
			}		
		}	
			
		String filterJsonString = JsonUtil.getFilterJsonString(result,
				filter == null ? ObjectDefinition.DEFAULT_FILTER : filter);
		
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return response;
	}

	@Operation(description = "오브젝트 정의 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/{object_id}")
	@Permission("lwm2m/permission/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByObjectID(@PathParam("object_id") Integer id) {	
		
		Response response;	
			
		String filterJsonString = JsonUtil.getFilterJsonString(objectService.findOneByObjectID(id),	ObjectDefinition.DEFAULT_FILTER);			
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}
		
	@Operation(description = "오브젝트 접근 권한 중복 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/idcheck/{object_id}")
	@Permission("lwm2m/permission/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response objectIDCheck(@PathParam("object_id") Integer id) {
		
		Response response;				
		ObjectPermission objectAuth = objectAuthService.findOneByObjectAuthID(id);				

		response = Response.status(Status.OK).entity(objectAuth == null).build();	
		
		return response;
	}
	
	@Operation(description = "리소스 정의 전체 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ResourceDefinition list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/resources")
	@Permission("lwm2m/permission/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findResourceList(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {

		Response response;		
		String filterJsonString, filter = StringUtils.isBlank(searchParam.getFilter()) ? ResourceDefinition.DEFAULT_FILTER : searchParam.getFilter();
		
		if(searchParam.getSort() == null) {
			Map<String, String> defaultSort = new LinkedHashMap<String, String>();
			defaultSort.put("id", "asc");
			
			searchParam.setSort(defaultSort);
		}				
		
		filterJsonString = JsonUtil.getFilterJsonString(resourceService.findAll(searchParam), filter);	
		
		response = Response.status(Status.OK).entity(filterJsonString).build();			
		
		return response;
	}

	@Operation(description = "오븍젝트 정의 전체 리소스 정의 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ResourceDefinition list in ObjectDefinition."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/{object_id}/resources")
	@Permission("lwm2m/permission/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findResoucesByObjectID(@PathParam("object_id") int objectId, @Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		
		Response response;	
		String filterJsonString, filter = StringUtils.isBlank(searchParam.getFilter()) ? ResourceDefinition.DEFAULT_FILTER : searchParam.getFilter();	

		if(searchParam.getSort() == null) {
			Map<String, String> defaultSort = new LinkedHashMap<String, String>();
			defaultSort.put("id", "asc");
			
			searchParam.setSort(defaultSort);
		}		
		
		ResultDataTable result = resourceService.findAll(objectId, searchParam);
		
		List<ResourceDefinition> rawData = (List<ResourceDefinition>) result.getData();
		List<Integer> ids = rawData.stream().map(x -> x.getId()).collect(Collectors.toList());
		List<ResourcePermission> permissions = (List<ResourcePermission>) resourceAuthService.findAll(objectId, ids).getData();
		
		for(ResourceDefinition o : rawData) {
			for(ResourcePermission p : permissions) {
				if(o.getId() == p.getId()) {
					o.setPermissions(p);
					break;
				}
			}		
		}			
		
		filterJsonString = JsonUtil.getFilterJsonString(result, filter);			
		
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}

	@Operation(description = "리소스 정의 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "ResourceDefinition."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/{object_id}/resources/{resource_id}")
	@Permission("lwm2m/permission/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneByfindOneByObjectIDNResourceID(@PathParam("object_id") Integer objectId,
			@PathParam("resource_id") Integer id) {
		
		Response response;		
			
		String filterJsonString = JsonUtil.getFilterJsonString(
				resourceService.findOneByObjectIdAndResourceId(objectId, id), ResourceDefinition.DEFAULT_FILTER);	
		
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}	
	
	@Operation(description = "리소스 접근 권한 중복 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/objects/{object_id}/resources/idcheck/{resource_id}")
	@Permission("lwm2m/permission/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response resourceIDCheck(@PathParam("object_id") Integer objectAuthId, @PathParam("resource_id") Integer id) {
		
		Response response;		
		
		ResourcePermission resourceAuth = resourceAuthService.findOneByfindOneByObjectAuthIDNResourceAuthID(objectAuthId, id);			
		response = Response.status(Status.OK).entity(resourceAuth == null).build();
		
		return response;
	}

	@Operation(description = "오브젝트 접근 권한 등록", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectPermission create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/objects")
	@Permission("lwm2m/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insert(ObjectPermission objectAuth, @Context UriInfo uriInfo) {
		
		Response response;				
		
		ObjectPermission objPermission = objectAuthService.insert(objectAuth);
		String filterJsonString = JsonUtil.getFilterJsonString(objPermission, ObjectPermission.DEFAULT_FILTER);		
		
		response = Response.status(Status.OK).entity(filterJsonString).build();				
		
		return response;
	}

	@Operation(description = "리소스 접근 권한 등록", responses = {
            @ApiResponse(responseCode = "200", description = "ResourcePermission create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),            
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/objects/{object_id}/resources")
	@Permission("lwm2m/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insert(ResourcePermission resourceAuth, @PathParam("object_id") int objectAuthId,  @Context UriInfo uriInfo) {
		
		Response response = null;		
		
		ResourcePermission rsPermission = resourceAuthService.insert(objectAuthId, resourceAuth);
		
		String filterJsonString = JsonUtil.getFilterJsonString(rsPermission, ResourcePermission.DEFAULT_FILTER);					
		response = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return response;
	}

	@Operation(description = "오브젝트 접근 권한 수정", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectPermission update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),       
            @ApiResponse(responseCode = "404", description = "ObjectPermission not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/objects")
	@Permission("lwm2m/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateObjectByObjectID(ObjectPermission objectAuth) {
		
		Response response;			
		
		ObjectPermission updated = objectAuthService.update(objectAuth);
		
		String filterJsonString = JsonUtil.getFilterJsonString(updated, ObjectPermission.DEFAULT_FILTER);		
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return response;
	}
	

	@Operation(description = "리소스 접근 권한 수정", responses = {
            @ApiResponse(responseCode = "200", description = "ResourcePermission update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),       
            @ApiResponse(responseCode = "404", description = "ResourcePermission not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/objects/{object_id}/resources")
	@Permission("lwm2m/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateResourceByResourceID(ResourcePermission resourceAuth,  @PathParam("object_id") int objectAuthId,  @Context UriInfo uriInfo) {
		
		Response response;		
		
		ResourcePermission updatedResource = resourceAuthService.update(objectAuthId, resourceAuth);
		
		String filterJsonString = JsonUtil.getFilterJsonString(updatedResource, ResourceDefinition.DEFAULT_FILTER);					
		response = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return response;
	}
	
	@Operation(description = "오브젝트 접근 권한 다중 부분 수정", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectPermission update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),       
            @ApiResponse(responseCode = "404", description = "ObjectPermission not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/objects")
	@Permission("lwm2m/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response patchMultiObject(List<ObjectPermission> objectAuthList) {
		
		Response response;

		List<ObjectPermission> updated = objectAuthService.insertOrUpdateMulti(objectAuthList);
		
		String filterJsonString = JsonUtil.getFilterJsonString(updated, ObjectPermission.DEFAULT_FILTER);			
		response = Response.status(Status.OK).entity(filterJsonString).build();			
		
		return response;
	}

	@Operation(description = "오브젝트 접근 권한  부분 수정", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectPermission update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),       
            @ApiResponse(responseCode = "404", description = "ObjectPermission not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/objects/{object_id}")
	@Permission("lwm2m/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response patchObjectByObjectID(ObjectPermission objectAuth,  @PathParam("object_id") Integer objectAuthId) {
		
		Response response;					
		
		ObjectPermission patched = objectAuthService.insertOrUpdate(objectAuthId, objectAuth);
		
		String filterJsonString = JsonUtil.getFilterJsonString(patched, ObjectPermission.DEFAULT_FILTER);
		response = Response.status(Status.OK).entity(filterJsonString).build();			
		
		return response;
	}
	
	@Operation(description = "리소스 접근 권한  다중 부분 수정", responses = {
            @ApiResponse(responseCode = "200", description = "ResourcePermission update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),       
            @ApiResponse(responseCode = "404", description = "ResourcePermission not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/objects/{object_id}/resources")
	@Permission("lwm2m/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response pathMultiResourceByObjectID(List<ResourcePermission> resourceAuthList,  @PathParam("object_id") Integer objectAuthId,  @Context UriInfo uriInfo) {

		Response response;			
		
		List<ResourcePermission> patched = resourceAuthService.insertOrUpdateMulti(objectAuthId, resourceAuthList);
		
		String filterJsonString = JsonUtil.getFilterJsonString(patched, ResourcePermission.DEFAULT_FILTER);	
		response = Response.status(Status.OK).entity(filterJsonString).build();			
		
		return response;
	}
	
	@Operation(description = "리소스 접근 권한  부분 수정", responses = {
            @ApiResponse(responseCode = "200", description = "ResourcePermission update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),       
            @ApiResponse(responseCode = "404", description = "ResourcePermission not found."),       
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/objects/{object_id}/resources/{resource_id}")
	@Permission("lwm2m/permission/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response pathResourceByResourceID(ResourcePermission resourceAuth,  @PathParam("object_id") Integer objectAuthId,  @PathParam("resource_id") Integer id, @Context UriInfo uriInfo) {

		Response response;			

		ResourcePermission patched = resourceAuthService.insertOrUpdate(objectAuthId, id, resourceAuth);
		
		String filterJsonString = JsonUtil.getFilterJsonString(patched, ResourcePermission.DEFAULT_FILTER);	
		response = Response.status(Status.OK).entity(filterJsonString).build();				
		
		return response;
	}
	
	@Operation(description = "전체 접근권한 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "All LwM2M Permission remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                  
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE	
	@Permission("lwm2m/permission/delete")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON})
	public Response deleteDefineAuthAll() {
		
		Response response;		
		
		objectAuthService.deleteDefineAuthAll();
		response = Response.status(Status.OK).build();			
		
		return response;
	}
	
	@Operation(description = "모든 오브젝트 접근 권한 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "All ObjectPermission remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),                  
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE	
	@Path("/objects")
	@Permission("lwm2m/permission/delete")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON})
	public Response deleteObjectAuthAll() {			
	
		Response response;		
		
		objectAuthService.deleteObjectAuths(null);
		response = Response.status(Status.OK).build();	
		
		return response;
	}	

	@Operation(description = "오브젝트 접근 권한 다중 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectPermission remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."), 
            @ApiResponse(responseCode = "404", description = "ObjectPermission not found."),     
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/objects/{object_id_list}")
	@Permission("lwm2m/permission/delete")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteObjectAuths(@PathParam("object_id_list") String objectAuthList) {
		
		Response response;	
		
		String[] arrayObjectAuths = objectAuthList.split(",");
		List<Integer> objectIds = Arrays.asList(arrayObjectAuths).stream().map(x -> Integer.parseInt(x)).collect(Collectors.toList());					
			
		objectAuthService.deleteObjectAuths(objectIds);
		response=  Response.status(Status.OK).build();		
		
		return response;
	}

	@Operation(description = "오브젝트의 전체 리소스 정의 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "ResourcePermission remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."), 
            @ApiResponse(responseCode = "404", description = "ObjectPermission not found."),     
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/objects/{object_id}/resources")
	@Permission("lwm2m/permission/delete")
	public Response deleteResourceAuthAll(@PathParam("object_id") Integer objectAuthId) {
		
		Response response;
		
		resourceAuthService.deleteByObjectAuthId(objectAuthId);
		response=  Response.status(Status.OK).build();		
		
		return response;
	}
	
	@Operation(description = "리소스 접근 권한 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "ResourcePermission remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."), 
            @ApiResponse(responseCode = "404", description = "{ ObjectPermission | ResourcePermission } not found."),     
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/objects/{object_id}/resources/{resource_id}")
	@Permission("lwm2m/permission/delete")
	public Response deleteResourcetAuth(@PathParam("object_id") Integer objectAuthId, @PathParam("resource_id") Integer id) {
		
		Response response;		
		
		resourceAuthService.deleteResourcetAuth(objectAuthId, id);
		response = Response.status(Status.OK).build();		
		
		return response;
	}	
}