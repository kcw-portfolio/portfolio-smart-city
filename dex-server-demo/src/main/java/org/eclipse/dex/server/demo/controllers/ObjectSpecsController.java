package org.eclipse.dex.server.demo.controllers;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.BeanParam;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.enums.InternalPath;
import org.eclipse.dex.server.demo.services.ObjectDefinitionService;
import org.eclipse.dex.server.demo.utils.GsonExclusionStrategy;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "LwM2M Object Spec")
@Path("/objectspecs")
public class ObjectSpecsController {
		
	private static final Logger LOG = LoggerFactory.getLogger(ObjectSpecsController.class);
	
	ObjectDefinitionService service;
	
	private Gson gson;
	
	@Inject
	public ObjectSpecsController(ObjectDefinitionService service) {
		this.service = service;		
		
		try {
			
			this.gson = new GsonBuilder()
					.setPrettyPrinting()
					.setExclusionStrategies(new GsonExclusionStrategy(InternalPath.DB_MODEL.getPackagePath() + ".ResourceDefinition.object"))
					.setExclusionStrategies(new GsonExclusionStrategy(InternalPath.DB_MODEL.getPackagePath() + ".ResourceDefinition.objectId"))				
					.create();
		} catch (Exception e) {			
			e.printStackTrace();
		}
	}
	
	@Operation(description = "오브젝트 정의 개별 조회 (연관 리소스 정의 포함x)", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition."),
            @ApiResponse(responseCode = "400", description = "Bad request."),    
            @ApiResponse(responseCode = "404", description = "ObjectDefinition not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{object_id}")
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findOneByObjectID(@PathParam("object_id") int id)
	{		  
		Response response;		
	   
    	Object object = service.findOneByObjectID(id);

    	//New 소스 - 무한 반복 금지
    	String jsonString ="";		
    	jsonString = gson.toJson(object);
    	response = Response.status(Status.OK).entity(jsonString).build();		
	    
	    return response;
	}
	
	@Operation(description = "오브젝트 정의 전체 목록 조회 (연관 오브젝트 정의 포함 x)", responses = {
            @ApiResponse(responseCode = "200", description = "ObjectDefinition list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),             
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Produces({ MediaType.APPLICATION_JSON})
	public Response findObjectList(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {		
	
		Response response;						
			
		ResultDataTable result = service.findAll(searchParam);
		
		String jsonString = gson.toJson(result.getTotal() == 0 ? result.getData() : result );
    	response = Response.status(Status.OK).entity(jsonString).build();					
		
		return response;
	}
	
}


