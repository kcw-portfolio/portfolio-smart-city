package org.eclipse.dex.server.demo.smartcity.base.controllers;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang3.ArrayUtils;
import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.UserRepository;
import org.eclipse.dex.server.demo.services.HierarchyItemService;
import org.eclipse.dex.server.demo.smartcity.base.dto.Content;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent.ErEventDto;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Er112vRepository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Er119Repository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Es112MtmdaReceptRepository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.MgRepository;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.eclipse.dex.server.demo.smartcity.module.util.Util;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.MappingUtils;
import org.eclipse.dex.server.demo.utils.ModelMapperUtils;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "events/histories")
@Path("/events")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class ErEventController {

	private static final Logger LOG = LoggerFactory.getLogger(ErEventController.class);

	ErEventService erEventService;
	HierarchyItemService iService;

	@Inject
	public ErEventController(ErEventService erEventService, HierarchyItemService iService) {
		this.erEventService = erEventService;
		this.iService = iService;
	}

	@Operation(description = "이벤트 이력 조회", responses = { @ApiResponse(responseCode = "200", description = "All list."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/histories")
	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAll(@Context HttpServletRequest req) {
		Response response = null;
		//		String filter = ErEvent.DEFAULT_FILTER;
		ResultDataTable result;
		String filterJsonString;
		SearchParam searchParam = null;
		Boolean flag = true;
		
		ErEventDto dest = null;

		try {

			HttpSession session = req.getSession();
			User user = (User) session.getAttribute("LOGIN");

			if (req.getParameterMap().size() > 0) {
				searchParam = new SearchParam(req, null);
			}

			String[] permissions = user.getPermissions();
			String permissionId = "";

			// 이벤트 종류 참조
			List<Long> depth = Arrays.asList(ArrayUtils.toObject(new long[] { 0 }));

			ResultDataTable eventList = iService.findAllByIdOfHierarchyGroupAndDepthIn("events", depth, null);
			List<HierarchyItem> hItem = (List<HierarchyItem>) eventList.getData();
			List<String> nameList = hItem.stream().filter(x -> nonNull(x.getAddress())).map(x -> x.getAddress()).collect(Collectors.toList());
			String names = nameList.stream().collect(Collectors.joining(";"));
			String keys = "";

			// 1.관리자 여부 확인-프리패스 확인
			Long userLevelId = user.getLevel().getId();

			if (userLevelId < 900) {
				if (permissions != null) {
					for (String permit : permissions) {
						String permitId = permit;
						if (permitId != null) {
							if (permitId.contains("events/")) {
								permissionId += permitId.split("/")[1] + ";";
							}
						}
					}

					List<String> permissionIdList = Arrays.asList(permissionId.substring(0, permissionId.length() - 1).split(";")).stream().distinct().collect(Collectors.toList());

					List<String> origin_target = null;
					List<String> origin_keyword = null;

					List<String> target1 = new ArrayList<>();
					List<String> keyword1 = new ArrayList<>();

					List<String> target2 = new ArrayList<>();
					List<String> keyword2 = new ArrayList<>();
					
					List<String> joinTarget = new ArrayList<>();
					List<String> joinKeyword = new ArrayList<>();

					if (searchParam.getTarget() != null || searchParam.getKeyword() != null) {
						origin_target = Arrays.asList(searchParam.getTarget());
						origin_keyword = Arrays.asList(searchParam.getKeyword());
					}

					// 0. 기존의 것
					if (origin_target != null) {
						for (int i = 0; i < origin_target.size(); i++) {
							if (!origin_target.get(i).contains("serviceType")) {
								keyword1.add(origin_keyword.get(i));
								target1.add(origin_target.get(i));
							}
						}
					}

					// 1. 권한 넣기
					//					1-1. querystring 값이 있는 경우
//					1-1-1. 아예 없으면 값없음
					//					1-2. querystring 값이 없는 경우

					if (origin_keyword != null && origin_target != null && origin_target.contains("serviceType")) {
						for (int i = 0; i < permissionIdList.size(); i++) {
							for (int j = 0; j < origin_target.size(); j++) {
								if (permissionIdList.get(i).equals(origin_keyword.get(j))) {
									target2.add("^serviceType");
									keyword2.add(origin_keyword.get(j));
								}
							}
						}
						LOG.info("here1");
						if(keyword2.isEmpty()) {
							flag = false;
						}
					} else {
						for (int i = 0; i < permissionIdList.size(); i++) {
							if(nameList.contains(permissionIdList.get(i))){
								target2.add("^serviceType");
								keyword2.add(permissionIdList.get(i));
							}
						}
						if(keyword2.isEmpty()) {
							flag = false;
						}
						LOG.info("here2");
					}
					
					joinTarget.addAll(target1);
					joinTarget.addAll(target2);
					joinKeyword.addAll(keyword1);
					joinKeyword.addAll(keyword2);
					
					String[] targetArray = joinTarget.toArray(new String[joinTarget.size()]);
					String[] keywordArray = joinKeyword.toArray(new String[joinKeyword.size()]);
					
					if(targetArray == null || targetArray.length == 0 || keywordArray == null || keywordArray.length == 0) {
						searchParam.setTarget(null);
						searchParam.setKeyword(null);
						LOG.info("here3");
						LOG.info("searchParam3 : " + searchParam.toString());
					} else {
						searchParam.setTarget(targetArray);
						searchParam.setKeyword(keywordArray);
						LOG.info("here4");
						LOG.info("searchParam4 : " + searchParam.toString());
					}

					LOG.info("target1 : " + searchParam.getRawTarget());
					LOG.info("target2: " + searchParam.getRawKeyword());
					
					// 1-1. 걸러내는 것이 없으면 권한 붙임

					// 2. 권한 있는 것 중 타겟에 있는 것 (없으면 전체값이 null이 되어야함)

					//					List<String> resultList = new ArrayList<>();
					//					if (searchParam.getTarget() != null && searchParam.getKeyword() != null) {
					//						for (String str : searchParam.getKeyword()) {
					//							if (permissionIdList.contains(str) && !names.contains(str)) {
					//								resultList.add(str);
					//							}
					//						}
					//					}
					//
					//					if (resultList.isEmpty()) {
					//							resultList = permissionIdList;
					//					}
					//
					//					permissionId = String.join(";", resultList);
					//
					//					// 관리자 계정이 아닌경우 서치 파라미터 조작
					//					String targetString = "";
					//					for (int i = 0; i < resultList.size(); i++) {
					//						targetString += "^serviceType;";
					//					}
					//					targetString = targetString.substring(0, targetString.length() - 1);
					//
					//					String keywordString = permissionId;
					//					Integer index = null;
					//
					//					if (searchParam.getRawTarget() != null) {
					//						if (Arrays.stream(searchParam.getTarget()).anyMatch("serviceType"::equals)) {
					//							List<String> list = Arrays.stream(searchParam.getTarget()).collect(Collectors.toList());
					//							index = list.indexOf("serviceType");
					//							list.remove((int) index);
					//							String arr = list.size() == 0 ? null : String.join(";", list);
					//							searchParam.setRawTarget(arr);
					//						}
					//					}
					//
					//					if (searchParam.getRawKeyword() != null) {
					//						if (index != null) {
					//							List<String> list = Arrays.stream(searchParam.getKeyword()).collect(Collectors.toList());
					//							list.remove((int) index);
					//							String arr = list.size() == 0 ? null : String.join(";", list);
					//							searchParam.setRawKeyword(arr);
					//						}
					//					}
					//
					//					targetString = targetString + (searchParam.getRawTarget() == null ? "" : (";" + searchParam.getRawTarget()));
					//					searchParam.setTarget(targetString.split(";"));
					//					LOG.info("target1 : " + searchParam.getRawTarget());
					//
					//					keywordString = keywordString + (searchParam.getRawKeyword() == null ? "" : (";" + searchParam.getRawKeyword()));
					//					searchParam.setKeyword(keywordString.split(";"));
					//					LOG.info("target2 : " + searchParam.getRawKeyword());

				}
			}

			if (userLevelId >= 900) {

				for (int i = 0; i < nameList.size(); i++) {
					keys += "^serviceType;";
				}

				String originKey = isNull(searchParam.getKeyword()) ? "" : String.join(";", searchParam.getKeyword());
				String originTar = isNull(searchParam.getTarget()) ? "" : String.join(";", searchParam.getTarget());

				String keyword = isNull(names) || names.equals("") ? originKey : originKey.equals("") ? names : names + ";" + originKey;
				String target = isNull(keys) || keys.equals("") ? originTar : originTar.equals("") ? keys.substring(0, keys.length() - 1) : keys.substring(0, keys.length() - 1) + ";" + originTar;

				searchParam.setTarget(target.split(";"));
				searchParam.setKeyword(keyword.split(";"));
			}

			result = erEventService.findAll(searchParam);
			
			if(!flag) {
				result.setTotal(0);
				result.setData(new ArrayList<>());
			}
			
			List<ErEvent> list = (List<ErEvent>) result.getData();
			JSONArray json = new JSONArray();
			JSONObject bJson = new JSONObject();

			if (nonNull(result)) {

				/**
				 * 초기 화면 로딩시 이미 맵핑되었다고 오류 발생하여 제거 - Kwon
				ModelMapper mapper = ModelMapperUtils.getModelMapper();
				if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
					mapper.addMappings(new MappingUtils());
				}
				*/
				
				List<ErEvent<?>> temp = (List<ErEvent<?>>) result.getData();

				Type type = new TypeToken<ErEventDto<?>>() {
				}.getType();

				for (int i = 0; i < temp.size(); i++) {

					if (nonNull(temp.get(i))) {

						dest = convert(temp.get(i));

						if (dest.getServiceId() != null && dest.getServiceType() != null) {

							String sType = dest.getServiceType();
							Long sSeq = dest.getServiceId();
							switch (sType) {
							case "119F":
								Er119Repository er119 = RepositoryInterceptor.generateRepository(Er119Repository.class);
								dest.setContent(er119.findOneByErId(sSeq));
								break;
							case "112A":
								Es112MtmdaReceptRepository er112a = RepositoryInterceptor.generateRepository(Es112MtmdaReceptRepository.class);
								dest.setContent(er112a.getOneByReceptId(sSeq));
								break;
							case "112B":
								Er112vRepository er112b = RepositoryInterceptor.generateRepository(Er112vRepository.class);
								dest.setContent(er112b.findOneByErId(sSeq));
								break;
							case "DSC":
								MgRepository dsc = RepositoryInterceptor.generateRepository(MgRepository.class);
								dest.setContent(dsc.findOneByMgId(sSeq));
								break;
							}
						}

						Map map = Util.convertObjectToMap(dest);

						json.add(map);
					}
				}
			}

			if (userLevelId < 900 && user.getPermissions() == null) {
				result = new ResultDataTable();
				result.setTotal(0);
				result.setData(new ArrayList<ErEvent<?>>());
				filterJsonString = JsonUtil.getFilterJsonString(result, null);
			} else {
				bJson.put("total", result.getTotal());
				bJson.put("data", json);
				filterJsonString = JsonUtil.getFilterJsonString(bJson, null);
			}

			//			filter = StringUtils.isBlank(searchParam.getFilter()) ? ErEvent.DEFAULT_FILTER : searchParam.getFilter();
			response = Response.status(Response.Status.OK).entity(filterJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "이벤트 이력 개별 조회", responses = { @ApiResponse(responseCode = "200", description = "data"), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "Seq not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/histories/{seq}")
	//    @Permission(value = "user/account/read"/*, allow_self = true*/)
	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneBySeq(@PathParam("seq") Long seq, @Context HttpServletRequest req) {
		Response response;

		HttpSession session = req.getSession();
		User user = (User) session.getAttribute("LOGIN");

		Boolean permit = false;

		String permissionId = null;

		ErEvent find = null;

		ErEventDto dest = null;

		try {

			if (seq == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}

			find = erEventService.findOneBySeq(seq);

			if (find == null) {
				throw new GwanakException(Response.Status.NOT_FOUND, "data not exist.");
			}

			if (nonNull(find)) {

				dest = convert(find);

				if (dest.getServiceId() != null && dest.getServiceType() != null) {
					String sType = dest.getServiceType();
					Long sSeq = dest.getServiceId();

					switch (sType) {
					case "119F":
						Er119Repository er119 = RepositoryInterceptor.generateRepository(Er119Repository.class);
						dest.setContent(er119.findOneByErId(sSeq));
						break;
					case "112A":
						Es112MtmdaReceptRepository er112a = RepositoryInterceptor.generateRepository(Es112MtmdaReceptRepository.class);
						dest.setContent(er112a.getOneByReceptId(sSeq));
						break;
					case "112B":
						Er112vRepository er112b = RepositoryInterceptor.generateRepository(Er112vRepository.class);
						dest.setContent(er112b.findOneByErId(sSeq));
						break;
					case "DSC":
						MgRepository dsc = RepositoryInterceptor.generateRepository(MgRepository.class);
						dest.setContent(dsc.findOneByMgId(sSeq));
						break;
					}
				}
			}

			// 1.관리자 여부 확인-프리패스 확인
			//			Long userLevelId = user.getLevel().getId();
			//			if (userLevelId < 900) {
			//				if (user != null && user.getPermissions() != null) {
			//					
			//					List<UserPermission> userPermit = user.getPermissions();
			//					
			//					for(UserPermission up : userPermit) {
			//						String upId = up.getId();
			//						if(upId != null && upId.contains("read")) {
			//							permissionId = upId;
			//						}
			//					}
			//
			//					// 관리자 계정이 아닌경우 서치 파라미터 조작
			//					List<UserPermission> findPermission = find.getUser().getPermissions();
			//					
			//					for(UserPermission fp : findPermission) {
			//						if (permissionId.equals(fp.getId())) {
			//							permit = true;
			//						}
			//					}
			//
			//				}
			//			} else {
			//				permit = true;
			//			}

			String filteredJsonString;
			Map map = Util.convertObjectToMap(dest);

			JSONParser parser = new JSONParser();
			JSONObject json = new JSONObject();

			//			if (permit) {

			for (int i = 0; i < map.size(); i++) {
				json.putAll(map);
			}

			//			} else {
			//				json = null;
			//			}

			filteredJsonString = JsonUtil.getFilterJsonString(json, null);

			response = Response.status(Response.Status.OK).entity(filteredJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	private ErEventDto convert(ErEvent find) {
		ErEvent temp = find;

		Type type = new TypeToken<ErEventDto<?>>() {
		}.getType();
		
		ModelMapper mapper = ModelMapperUtils.getModelMapper();

		/**
		 * 초기 화면 로딩시 이미 맵핑되었다고 오류 발생하여 제거 - Kwon
		if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}
 		*/
		if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}

		ErEventDto<?> destination = mapper.map(temp, type);

		return destination;
	}

	@Operation(description = "계층그룹의 전체 계층아이템 목록 조회(권한없음)", responses = { @ApiResponse(responseCode = "200", description = "HierarchyItem list in HierarchyGroup."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/hierarchies")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAllRootItemById(/* @PathParam("hierarchy_group_id") String id, */@Context HttpServletRequest req, @BeanParam SearchParam searchParam) {

		Response rtnResponse = null;

		ObjectMapper mapper = new ObjectMapper();
		Map<String, List<Map<String, HierarchyItem>>> converted;

		String filterJsonString;

		String filter = "seq,parent,depth,name,arrange,updated,inserted,files,childrenCount,id,address,tel,icon";
		String filter2 = "seq,parent,depth,name,arrange,updated,inserted,children,childrenCount,id,files,address,tel,icon";

		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
			filter = searchParam.getFilter();
			filter2 = searchParam.getFilter();
		}

		Object result = iService.findAllRootByHierarchyGroupIdForSmartCity("events", searchParam, null);

		if (result instanceof ResultDataTable) {
			filterJsonString = JsonUtil.getFilterJsonString(result, (filter == null ? HierarchyItem.DEFAULT_FILTER : filter));

			converted = new HashMap<>();

			try {
				converted.put("children", mapper.readValue(filterJsonString, List.class));
				filterJsonString = mapper.writeValueAsString(converted);
			} catch (Exception e) {
				throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
			}
		} else {
			filterJsonString = JsonUtil.getFilterJsonString(result, (filter2 == null ? HierarchyItem.DEFAULT_FILTER : filter2));
		}

		rtnResponse = Response.status(Status.OK).entity(filterJsonString).build();
		return rtnResponse;
	}

	@Operation(description = "이벤트 최신 상태 조회", responses = { @ApiResponse(responseCode = "200", description = "HierarchyItem list in HierarchyGroup."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "HierarchyGroup not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/progress")
	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findNewAll(@Context HttpServletRequest req) {

		Response rtnResponse = null;

		//		String filterJsonString;

		String filter = "total,data";

		HttpSession session = req.getSession();
		User user = (User) session.getAttribute("LOGIN");

		SearchParam searchParam = null;

		if (req.getParameterMap().size() > 0) {
			searchParam = new SearchParam(req, null);
		}

		if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
			filter = searchParam.getFilter();
		}

		ResultDataTable result = erEventService.findNewAll(searchParam, user);

		//		filterJsonString = JsonUtil.getFilterJsonString(result, filter);

		rtnResponse = Response.status(Status.OK).entity(result).build();
		return rtnResponse;
	}

	@Operation(description = "이벤트 단일 수정", responses = { @ApiResponse(responseCode = "200", description = "data update success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@PUT
	@Path("/histories/{seq}")
	//	@Permission(value = "user/account/write")
	@Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateEvent(Content erEvent, @PathParam("seq") Long seq) {

		Response response;

		ErEvent event = new ErEvent();

		ErEventDto dest = new ErEventDto();

		try {

			if (erEvent == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}

			erEventService.updateTotalOne(seq, erEvent);

			event.setUpdated(new Date());

			ErEvent updated = erEventService.updateOne(seq, event);

			dest = convert(updated);

			switch (updated.getServiceType()) {
			case "119F":
				Er119Repository er119 = RepositoryInterceptor.generateRepository(Er119Repository.class);
				dest.setContent(er119.findOneByErId(updated.getServiceId()));
				break;
			case "112A":
				Es112MtmdaReceptRepository er112a = RepositoryInterceptor.generateRepository(Es112MtmdaReceptRepository.class);
				dest.setContent(er112a.getOneByReceptId(updated.getServiceId()));

				break;
			case "112B":
				Er112vRepository er112b = RepositoryInterceptor.generateRepository(Er112vRepository.class);
				dest.setContent(er112b.findOneByErId(updated.getServiceId()));
				break;
			case "DSC":
				MgRepository dsc = RepositoryInterceptor.generateRepository(MgRepository.class);
				dest.setContent(dsc.findOneByMgId(updated.getServiceId()));
				break;
			}
			UserRepository uRepository = RepositoryInterceptor.generateRepository(UserRepository.class);
			//			dest.setUser(uRepository.findOneBySeq(updated.getUser().getSeq()));

			Map map = Util.convertObjectToMap(dest);

			JSONParser parser = new JSONParser();
			JSONObject json = new JSONObject();

			for (int i = 0; i < map.size(); i++) {
				json.putAll(map);
			}

			String filterJsonString = JsonUtil.getFilterJsonString(json, ErEvent.DEFAULT_FILTER);

			response = Response.status(Response.Status.OK).entity(filterJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "이벤트 다중 삭제", responses = { @ApiResponse(responseCode = "200", description = "Sms template remove success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "Seq not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@DELETE
	@Path("/histories/{seq_list}")
	//	@Permission("user/account/delete")
	@Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteOne(@PathParam("seq_list") String list) {

		Response response;
		String[] seqList = list.split(",");

		try {

			if (seqList.length == 0) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "Invalid request.");
			}

			erEventService.delete(seqList);

			response = Response.status(Response.Status.OK).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "이벤트 이력 조회", responses = { @ApiResponse(responseCode = "200", description = "All list."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/process")
	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAllProcess(@Context HttpServletRequest req) {
		Response response = null;
		//		String filter = ErEvent.DEFAULT_FILTER;
		ResultDataTable result;
		String filterJsonString;
		SearchParam searchParam = null;

		ErEventDto dest = null;

		try {

			HttpSession session = req.getSession();
			User user = (User) session.getAttribute("LOGIN");
			searchParam = new SearchParam(req, null);

			//			if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
			//				filter = searchParam.getFilter();
			//
			//			}

			String[] permissions = user.getPermissions();
			String permissionId = null;

			// 1.관리자 여부 확인-프리패스 확인
			Long userLevelId = user.getLevel().getId();

			if (userLevelId < 900) {
				if (permissions != null) {
					for (String permit : permissions) {
						String permitId = permit;
						if (permitId != null && permitId.contains("read")) {
							permissionId = permitId.split("/")[1];
						}
					}

					// 관리자 계정이 아닌경우 서치 파라미터 조작
					String targetString = "serviceType";
					String keywordString = permissionId;

					if (searchParam.getRawTarget() != null) {
						targetString += ";" + searchParam.getRawTarget();
					}

					if (searchParam.getRawKeyword() != null) {

						keywordString += ";" + searchParam.getRawKeyword();
					}

					searchParam.setTarget(targetString.split(";"));
					searchParam.setKeyword(keywordString.split(";"));
				}
			}

			result = erEventService.findAll(searchParam);

			JSONArray json = new JSONArray();
			JSONObject bJson = new JSONObject();

			if (nonNull(result)) {
				List<ErEvent<?>> temp = (List<ErEvent<?>>) result.getData();

				Type type = new TypeToken<ErEventDto<?>>() {
				}.getType();

				ModelMapper mapper = ModelMapperUtils.getModelMapper();

				if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
					mapper.addMappings(new MappingUtils());
				}

				for (int i = 0; i < temp.size(); i++) {

					if (nonNull(temp.get(i))) {

						dest = convert(temp.get(i));

						if (dest.getServiceId() != null && dest.getServiceType() != null) {
							String sType = dest.getServiceType();
							Long sSeq = dest.getServiceId();
							switch (sType) {
							case "119F":
								Er119Repository er119 = RepositoryInterceptor.generateRepository(Er119Repository.class);
								dest.setContent(er119.findOneByErId(sSeq));
								break;
							case "112A":
								Es112MtmdaReceptRepository er112a = RepositoryInterceptor.generateRepository(Es112MtmdaReceptRepository.class);
								dest.setContent(er112a.getOneByReceptId(sSeq));
								break;
							case "112B":
								Er112vRepository er112b = RepositoryInterceptor.generateRepository(Er112vRepository.class);
								dest.setContent(er112b.findOneByErId(sSeq));
								break;
							case "DSC":
								MgRepository dsc = RepositoryInterceptor.generateRepository(MgRepository.class);
								dest.setContent(dsc.findOneByMgId(sSeq));
								break;
							}
						}
					}

					Map map = Util.convertObjectToMap(dest);
					json.add(map);

				}
			}

			if (userLevelId < 900 && user.getPermissions() == null) {
				result = new ResultDataTable();
				result.setTotal(0);
				result.setData(new ArrayList<ErEvent<?>>());
				filterJsonString = JsonUtil.getFilterJsonString(result, null);
			} else {
				if (isNull(result.getTotal()) || result.getTotal() == 0) {
					filterJsonString = JsonUtil.getFilterJsonString(json, null);
				} else {
					bJson.put("total", result.getTotal());
					bJson.put("data", json);
					filterJsonString = JsonUtil.getFilterJsonString(bJson, null);
				}
			}

			//			filter = StringUtils.isBlank(searchParam.getFilter()) ? ErEvent.DEFAULT_FILTER : searchParam.getFilter();

			response = Response.status(Response.Status.OK).entity(filterJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

}
