package org.eclipse.dex.server.demo.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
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
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.DexServerDemo;
import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.HierarchyTitle;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.HierarchyGroupService;
import org.eclipse.dex.server.demo.services.HierarchyItemService;
import org.eclipse.dex.server.demo.services.HierarchyTitleService;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.EventInfoStructure;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Hierarchy")
@Path("/hierarchies")
@Singleton
public class HierarchyController {

	private static final Logger LOG = LoggerFactory.getLogger(HierarchyController.class);
	
	HierarchyGroupService gService;
	HierarchyTitleService tService;
	HierarchyItemService iService;  
	
	@Inject
	public HierarchyController(HierarchyGroupService gService, HierarchyTitleService tService, HierarchyItemService iService) {
		this.gService = gService;
		this.tService = tService;
		this.iService = iService;		
	}	
	
	@Operation(description = "전체 계층그룹 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyGroup list."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAllCategories(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		
		Response rtnResponse = null;				
		
		String filter = HierarchyGroup.DEFAULT_FILTER;		
		
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {			
			filter = searchParam.getFilter();
		}
		
		ResultDataTable result = gService.findAll(searchParam);
		
		String filterJsonString = JsonUtil.getFilterJsonString(result, filter);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	

		return rtnResponse;
	}	
	
	@Operation(description = "계층그룹 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyGroup."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{id}")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneGroupById(@PathParam("id") String id, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;							
			
		HierarchyGroup find = HierarchyGroupService.findOneById(id);	
		
		String filterJsonString = JsonUtil.getFilterJsonString(find, HierarchyGroup.DEFAULT_FILTER);				
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();					

		return rtnResponse;
	}
	
	@Operation(description = "계층그룹 아이디 중복 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE, 중복 : FALSE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/ids/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response isExistId(String id, @Context HttpServletRequest req) {
		Response rtnResponse = null;		
		HierarchyGroup result = HierarchyGroupService.findOneById(id);
								
		rtnResponse = Response.status(Status.OK).entity(result == null).build();	
		return rtnResponse;		
	}
	
	@Operation(description = "계층그룹 등록", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyGroup create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),           
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })	
	public Response insertCategoryGroup(HierarchyGroup insert, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;		
								
		HierarchyGroup inserted = gService.insert(insert);
		
		String filterJsonString = JsonUtil.getFilterJsonString(inserted, HierarchyGroup.DEFAULT_FILTER);			
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	

		return rtnResponse;		
	}		
	
	@Operation(description = "계층그룹 검색", responses = {
			 @ApiResponse(responseCode = "200", description = "Matched result."),
	         @ApiResponse(responseCode = "400", description = "Bad Request."),	    
	         @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{column}/matches")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })	
	public Response searchMatchedGroup(@PathParam("column") String column, String[] parameters, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;
		final String filter = "(*)["+HierarchyGroup.DEFAULT_FILTER +"]";	
							
		Map<Object, List<HierarchyGroup>> matched = gService.findMatched(column, parameters);
		
		String filterJsonString = JsonUtil.getFilterJsonString(matched, filter);			
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		

		return rtnResponse;		
	}

	@Operation(description = "계층그룹 업데이트", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyGroup update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/{seq}")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateCategoryGroup(@PathParam("seq") long seq, HierarchyGroup update, @Context HttpServletRequest req) {

		Response rtnResponse = null;		
		
		if(update != null) {
			update.setSeq(seq);
		}
		
		HierarchyGroup updated = gService.update(update);
		
		String filterJsonString = JsonUtil.getFilterJsonString(updated, HierarchyGroup.DEFAULT_FILTER);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	
		
		return rtnResponse;	
	}
	
	@Operation(description = "계층그룹 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyGroup delete success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/{seq}")	
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteCategoryGroup(@PathParam("seq") long seq, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;				
		
		gService.delete(seq);
		rtnResponse = Response.status(Status.OK).build();		
		
		return rtnResponse;	
	}
	
	/* ------------------------------------------------ */
	@Operation(description = "계층그룹의 전체 계층타이를 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "All HierarchyTitle in HierarchyGroup"),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{id}/titles")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAllTitlesById(@PathParam("id") String id, @Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		
		Response rtnResponse = null;			
		String filter = HierarchyTitle.DEFAULT_FILTER;		
		
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {			
			filter = searchParam.getFilter();
		}
		
		ResultDataTable finds = tService.findAllByCategoryGroupId(id, searchParam);
		
		String filterJsonString = JsonUtil.getFilterJsonString(finds, filter);	
		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	

		return rtnResponse;
	}
	
	@Operation(description = "계층타이틀 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyTitle in HierarchyGroup"),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup or HierarchyTitle not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{hierarchy_group_id}/titles/{hierarchy_title_seq}")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAllTitlesById(@PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_title_seq") long seq, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;			
		String filter = HierarchyTitle.DEFAULT_FILTER;						
	
		HierarchyTitle find = tService.findOneByGroupIdAndSeq(id, seq);
		
		String filterJsonString = JsonUtil.getFilterJsonString(find, filter);				
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		

		return rtnResponse;
	}
	
	@Operation(description = "계층타이틀 등록", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyTitle create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{hierarchy_group_id}/titles")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insertCategoryTitle(@PathParam("hierarchy_group_id") String id, HierarchyTitle insert, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;	
		String filter = HierarchyTitle.DEFAULT_FILTER;		
		
		HierarchyTitle inserted = tService.insert(id, insert);
		
		String filterJsonString = JsonUtil.getFilterJsonString(inserted, filter);	
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	

		return rtnResponse;		
	}	

	@Operation(description = "계층타이틀  수정", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyTitle update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{HierarchyGroup | HierarchyTitle} not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/{hierarchy_group_id}/titles/{hierarchy_title_seq}")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateCategoryTitle(@PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_title_seq") long seq, HierarchyTitle update, @Context HttpServletRequest req) {

		Response rtnResponse = null;			
		
		HierarchyTitle updated = tService.update(id, seq, update);
		
		String filterJsonString = JsonUtil.getFilterJsonString(updated, HierarchyTitle.DEFAULT_FILTER);			
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		
		
		return rtnResponse;	
	}
	
	@Operation(description = "계층타이틀 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyTitle remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{HierarchyGroup | HierarchyTitle} not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/{hierarchy_group_id}/titles/{hierarchy_title_seq}")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteCategoryTitle(@PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_title_seq") long seq, @Context HttpServletRequest req) {
		Response rtnResponse = null;			
		
		tService.delete(id, seq);
		rtnResponse = Response.status(Status.OK).build();	
		
		return rtnResponse;	
	}	

	@Operation(description = "계층타이틀 중복검사(Depth)", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE, 중복 : FALSE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{hierarchy_group_id}/titles/depths/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response isExistDepthInCategoryGroup(@PathParam("hierarchy_group_id") String id, @Parameter(description = "Target depth.") long depth, @Context HttpServletRequest req) {
		Response rtnResponse = null;					
					
		rtnResponse = Response.status(Status.OK).entity(tService.checkByIdAndDepth(id, depth)).build();
		return rtnResponse;		
	}	
	
	@Operation(description = "계층그룹의 최대 깊이 계층타이틀 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Max depth HierarchyTitle seq."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{hierarchy_group_id}/titles/depths/max")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response getMaxDepth(@PathParam("hierarchy_group_id") String id, @Context HttpServletRequest req) {
		Response rtnResponse = null;		
												
		rtnResponse = Response.status(Status.OK).entity(tService.getMaxDepthByGroupId(id)).build();	
		return rtnResponse;		
	}	
	
	/* ------------------------------------------------------------ */
	@Operation(description = "계층그룹의 전체 계층아이템 목록 평탄화 조회", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyItem list in HierarchyGroup."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/items")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAll(@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		
		Response rtnResponse = null;			
		
		ObjectMapper mapper = new ObjectMapper();
//		Map<String, List<Map<String,HierarchyItem>>> converted;
		
		String filterJsonString;		
		
		String filter = "seq,parent,depth,name,arrange,updated,inserted,files,childrenCount,id,address,tel,icon";
		String filter2 = "seq,parent,depth,name,arrange,updated,inserted,children,childrenCount,id,files,address,tel,icon";				
			
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {			
			filter = searchParam.getFilter();
			filter2 = searchParam.getFilter();				
		}						   
			
		Object result = iService.findAll(searchParam);
		
		if(result instanceof ResultDataTable) {			
			filterJsonString = JsonUtil.getFilterJsonString(result, (filter==null ? HierarchyItem.DEFAULT_FILTER : filter));	
			
//			converted = new HashMap<>();
//			
//			try {
//				converted.put("children", mapper.readValue(filterJsonString, List.class));
//				filterJsonString = mapper.writeValueAsString(converted);
//			}catch(Exception e) {
//				throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
//			}						
		}else {
			filterJsonString = JsonUtil.getFilterJsonString(result, (filter2==null ? HierarchyItem.DEFAULT_FILTER : filter2));	
		}	
		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	
		return rtnResponse;		
	}
	
	@Operation(description = "계층그룹의 전체 계층아이템 목록 조회", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyItem list in HierarchyGroup."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{hierarchy_group_id}/items")	
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAllRootItemById(@PathParam("hierarchy_group_id") String id, @Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		
		Response rtnResponse = null;			
		
		ObjectMapper mapper = new ObjectMapper();
		Map<String, List<Map<String,HierarchyItem>>> converted;
		
		String filterJsonString;		
		
		String filter = "seq,parent,depth,name,arrange,updated,inserted,files,childrenCount,id,address,tel,icon";
		String filter2 = "seq,parent,depth,name,arrange,updated,inserted,children,childrenCount,id,files,address,tel,icon";				
			
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {			
			filter = searchParam.getFilter();
			filter2 = searchParam.getFilter();				
		}						   
			
		Object result = iService.findAllRootByHierarchyGroupId(id, searchParam, LoginInfo.getLoginInfo(req));
		
		if(result instanceof ResultDataTable) {			
			filterJsonString = JsonUtil.getFilterJsonString(result, (filter==null ? HierarchyItem.DEFAULT_FILTER : filter));	
			
			converted = new HashMap<>();
			
			try {
				converted.put("children", mapper.readValue(filterJsonString, List.class));
				filterJsonString = mapper.writeValueAsString(converted);
			}catch(Exception e) {
				throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
			}						
		}else {
			filterJsonString = JsonUtil.getFilterJsonString(result, (filter2==null ? HierarchyItem.DEFAULT_FILTER : filter2));	
		}	
		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	
		return rtnResponse;		
	}
	
	@Operation(description = "스마트시티 이벤트 목록 조회", responses = { @ApiResponse(responseCode = "200", description = "Hierarchy Event list."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/{hierarchy_group_id}/items/addresses")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAllEventCategories(@Context HttpServletRequest req, @PathParam("hierarchy_group_id") String id, @BeanParam SearchParam searchParam) {
		
		String filter = null;
		Response rtnResponse = null;
		JSONObject json = null;
		
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
			filter = searchParam.getFilter();
		}

		Map<String, Object> result = iService.findAllAddress(req, id, searchParam);
		
		json = new JSONObject(result);
		
		String filterJsonString = JsonUtil.getFilterJsonString(json, filter);
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();

		return rtnResponse;
	}

	
	@Operation(description = "계층아이템 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyItem in HierarchyGroup."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{HierarchyGroup | HierarchyItem} not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{hierarchy_group_id}/items/{idOrSeq}")	
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findChildBySeq(@PathParam("hierarchy_group_id") String id, @NotNull(message = "Empty path paremeter.")@PathParam("idOrSeq") String idOrSeq, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;			
		final String filter = "seq,parent,depth,name,arrange,updated,inserted,children,id,files,address,tel,icon";
		Long itemSeq = null;
		String itemId = null;
		HierarchyItem child;							
		
		if(StringUtils.isNumeric(idOrSeq)) {
			itemSeq = Long.parseLong(idOrSeq);
		}else {
			itemId = idOrSeq;
		}		
		
		if(itemSeq != null) {
			child = iService.findChildBySeq(id, itemSeq, LoginInfo.getLoginInfo(req));
		}else {
			child = iService.findChildById(id, itemId);
		}			
		
		String filterJsonString = JsonUtil.getFilterJsonString(child, filter);	
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();	

		return rtnResponse;
	}
	
	@Operation(description = "계층아이템 검색", responses = {
            @ApiResponse(responseCode = "200", description = "Matched HierarchyItem."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{hierarchy_group_id}/items/search")	
	@Produces({ MediaType.APPLICATION_JSON })
	public Response searchName(@PathParam("hierarchy_group_id") String id, @QueryParam("name") String name, @Context HttpServletRequest req, @BeanParam SearchParam searchParam) {
		
		Response rtnResponse = null;		
		String filter = "seq,parent,depth,name,arrange,updated,inserted,childrenCount,children,id,address,tel,icon";		
		
		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {			
			filter = searchParam.getFilter();		
		}
		
		List<HierarchyItem> result = iService.findAllContainsName(id, name, searchParam);
		
		Map<String, List<HierarchyItem>> converted = new HashMap<>();					
		converted.put("children", result);
		
		String filterJsonString = JsonUtil.getFilterJsonString(converted, "(*)["+ filter +"]");				
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();
		
		return rtnResponse;
	}
	
	@Operation(description = "계층아이템 이동", responses = {
            @ApiResponse(responseCode = "200", description = "Moved HierarchyItem."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{HierarchyGroup | HierarchyItem} not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PATCH
	@Path("/{hierarchy_group_id}/items/{hierarchy_item_seq}")	
	@Produces({ MediaType.APPLICATION_JSON })
	public Response moveItems(@PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_item_seq") long seq, Map<String,Object> param) {
		
		Response rtnResponse = null;			
		String filter = HierarchyItem.DEFAULT_FILTER;			
			
		List<HierarchyItem> updatedList = iService.moveItems(new HierarchyItem(new HierarchyGroup(id), seq), param);
		
		String filterJsonString = JsonUtil.getFilterJsonString(updatedList, filter);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		

		return rtnResponse;
	}

	@Operation(description = "계층아이템 추가", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyItem create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{ HierarchyGroup | HierarchyItem } not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{hierarchy_group_id}/items/{hierarchy_item_seq}")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insertItemByPosition(@PathParam("hierarchy_group_id") String id, @Parameter(description = "기준 대상 Seq") @PathParam("hierarchy_item_seq") long targetSeq,
			@Parameter(description = "position : \"before\" | \"after\" | \"child\" }") HierarchyItem insert, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;		
		String filter = HierarchyItem.DEFAULT_FILTER;			
		
		HierarchyItem inserted = iService.insert(id, insert, targetSeq);		
		
		String filterJsonString = JsonUtil.getFilterJsonString(inserted, filter);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();		 

		return rtnResponse;
	}	
	
	@Operation(description = "계층아이템 수정", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyItem update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{HierarchyGroup | HierarchyItem} not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@PUT
	@Path("/{hierarchy_group_id}/items/{hierarchy_item_seq}")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response updateName(@PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_item_seq") long targetSeq, HierarchyItem update, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;		
		String filter = HierarchyItem.DEFAULT_FILTER;		
		
		HierarchyItem updated = iService.update(id, targetSeq, update);		
		
		String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);		
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();			

		return rtnResponse;
	}	
	
	@Operation(description = "최상위 계층아이템(Depth = 0) 등록", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyItem create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{hierarchy_group_id}/items")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insertRootItem(@PathParam("hierarchy_group_id") String id, HierarchyItem insert, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;		
		String filter = HierarchyItem.DEFAULT_FILTER;	
		
		String name = insert.getName().trim();
		if (name.contains("119") && name.contains("긴급출동")) {
			insert.setAddress("119F");
		} else if (name.contains("112")) {
			if (name.contains("긴급출동")) {
				insert.setAddress("112A");
			} else if (name.contains("긴급영상")) {
				insert.setAddress("112B");
			}
		} else if (name.contains("사회적") && name.contains("약자")) {
			insert.setAddress("DSC");
		} else if (name.contains("긴급재난")) {
			insert.setAddress("DUC");
		} 
		
		HierarchyItem inserted = iService.insertRoot(id, insert);
		
		String filterJsonString = JsonUtil.getFilterJsonString(inserted, filter);			
		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();
		
		// 21.09.09 - by kwon
		// 소켓 이벤트 등록시 소켓 스레드 구동
		// 21.11.09 - 이름에 아이콘이 없는경우 서비스로 인식등록
		name = inserted.getName().trim();
		Long seq = inserted.getSeq();
		if (!name.contains("아이콘")) {
			if (name.contains("119") && name.contains("긴급출동")) {
				for (String[] array: EventInfoStructure.list119F) {
					HierarchyItem hItem = new HierarchyItem();
					hItem.setName(array[0]);
					hItem.setAddress(array[1]);
					HierarchyItem insertedItem = iService.insert(id, hItem, seq);
				}
				DexServerDemo.socketListenStart("119");
			} else if (name.contains("112")) {
				if (name.contains("긴급출동")) {
					for (String[] array: EventInfoStructure.list112A) {
						HierarchyItem hItem = new HierarchyItem();
						hItem.setName(array[0]);
						hItem.setAddress(array[1]);
						HierarchyItem insertedItem = iService.insert(id, hItem, seq);
					}
				} else if (name.contains("긴급영상")) {
					for (String[] array: EventInfoStructure.list112B) {
						HierarchyItem hItem = new HierarchyItem();
						hItem.setName(array[0]);
						hItem.setAddress(array[1]);
						HierarchyItem insertedItem = iService.insert(id, hItem, seq);
					}
					DexServerDemo.socketListenStart("112v");
				}
			} else if (name.contains("사회적") && name.contains("약자")) {
				for (String[] array: EventInfoStructure.listDSC) {
					HierarchyItem hItem = new HierarchyItem();
					hItem.setName(array[0]);
					hItem.setAddress(array[1]);
					HierarchyItem insertedItem = iService.insert(id, hItem, seq);
				}
				DexServerDemo.socketListenStart("mg");
			} else if (name.contains("긴급재난")) {
				for (Object[] array: EventInfoStructure.listDUC) {
					HierarchyItem hItem = new HierarchyItem();
					hItem.setName(array[0].toString());
					hItem.setId(array[1].toString());
					HierarchyItem insertedItem = iService.insert(id, hItem, seq);
					Long insertedSeq = insertedItem.getSeq();
					for (String[] item: (String[][]) array[2]) {
						HierarchyItem hItem2 = new HierarchyItem();
						hItem2.setName(item[0]);
						hItem2.setAddress(item[1]);
						HierarchyItem insertedItem2 = iService.insert(id, hItem2, insertedSeq);
					}
				}
			} 
		}
		
		/* else if (name.contains("010") && name.contains("다람쥐")) {
			// 테스트 코드 - 010 다람쥐구조대 지원으로 등록
			// 내부 구조 자동등록 테스트
			for (Object[] array: EventInfoStructure.listSample) {
				HierarchyItem hItem = new HierarchyItem();
				System.out.println(array[0].toString() + ", " + array[1].toString());
				hItem.setName(array[0].toString());
				hItem.setId(array[1].toString());
				HierarchyItem insertedItem = iService.insert(id, hItem, seq);
				Long insertedSeq = insertedItem.getSeq();
				for (String[] item: (String[][]) array[2]) {
					HierarchyItem hItem2 = new HierarchyItem();
					hItem2.setName(item[0]);
					hItem2.setAddress(item[1]);
					System.out.println(item[0].toString() + ", " + item[1].toString());
					HierarchyItem insertedItem2 = iService.insert(id, hItem2, insertedSeq);
				}
			}
			// 소켓 테스트
			HierarchyItem underItem = new HierarchyItem();
			underItem.setName("테스트 컬럼");
			underItem.setAddress("test");
			HierarchyItem insertedItem = iService.insert(id, underItem, seq);
			DexServerDemo.socketListenStart("010");
		}
		*/
		return rtnResponse;
	}
	
	@Operation(description = "계층아이템 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "HierarchyItem delete success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{HierarchyGroup | HierarchyItem} not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/{hierarchy_group_id}/items/{hierarchy_item_seq}")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteItem(@PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_item_seq") long seq, @Context HttpServletRequest req) {
		Response rtnResponse = null;			
						
		// 21.09.09 - by kwon
		// 소켓 이벤트 삭제시 소켓 스레드 인터럽트
		HierarchyItem child = iService.findChildBySeq(id, seq, LoginInfo.getLoginInfo(req));
		String name = child.getName();
		
		iService.delete(new HierarchyItem(new HierarchyGroup(id), seq));
		rtnResponse = Response.status(Status.OK).build();
		
		// 21.09.09 - by kwon
		// 소켓 이벤트 삭제시 소켓 스레드 인터럽트
		if (name.contains("119") & name.contains("긴급출동")) {
			DexServerDemo.socketListenTerminate("119");
		} else if (name.contains("112") & name.contains("긴급영상")) {
			DexServerDemo.socketListenTerminate("112v");
		} else if (name.contains("사회적") & name.contains("약자")) {
			DexServerDemo.socketListenTerminate("mg");
		} else if (name.contains("010") & name.contains("다람쥐")) {
			// 테스트 코드 - 010 다람쥐구조대 지원으로 등록
			DexServerDemo.socketListenTerminate("010");
		}
		
		return rtnResponse;
	}	
	
	@Operation(description = "최상위 계층아이템 중복검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{HierarchyGroup | HierarchyItem} not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{hierarchy_group_id}/items/names/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response isExistNameInHierarchyGroup(@PathParam("hierarchy_group_id") String id, @Parameter(description = "hierarchy_item_name") String name, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;		
	
		rtnResponse = Response.status(Status.OK).entity(iService.checkByIdAndName(
				new HierarchyGroup(id), name, null)).build();		
		return rtnResponse;		
	}
	
	@Operation(description = "같은 깊이 중복아이템 존재여부 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "{HierarchyGroup | HierarchyItem} not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{hierarchy_group_id}/items/{hierarchy_item_seq}/names/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response isExistNameInHierarchyGroup(@PathParam("hierarchy_group_id") String id, @PathParam("hierarchy_item_seq") long parentSeq,
			@Parameter(description = "hierarchy_item_name") String name, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;									
		
		rtnResponse = Response.status(Status.OK).entity(iService.checkByIdAndName(
				new HierarchyGroup(id), name, new HierarchyItem(parentSeq))).build();		

		return rtnResponse;		
	}
	
	@Operation(description = "계층아이템 아이디 중복 검사", responses = {
            @ApiResponse(responseCode = "200", description = "사용가능 : TRUE"),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/{hierarchy_group_id}/items/ids/exists")
	@Consumes({ MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response checkDuplicateItemId(@PathParam("hierarchy_group_id") String hierarchyGroupId, 
			@Parameter(description = "hierarchy_item_name") String hierarchyItemId, @Context HttpServletRequest req) {
		
		Response rtnResponse = null;										
		
		rtnResponse = Response.status(Status.OK).entity(iService.checkByGroupIdAndItemId(
				hierarchyGroupId, hierarchyItemId)).build();		

		return rtnResponse;		
	}		

}
