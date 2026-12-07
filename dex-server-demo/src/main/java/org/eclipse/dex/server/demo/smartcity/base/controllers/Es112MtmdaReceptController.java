package org.eclipse.dex.server.demo.smartcity.base.controllers;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.io.File;
import java.net.URLEncoder;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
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
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.smartcity.base.dto.Base64Dto;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaRecept;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtchTemp;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchTempService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.net.HttpHeaders;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "es112MtmdaRecept")
@Path("/events/112mr")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class Es112MtmdaReceptController {

	private static final Logger LOG = LoggerFactory.getLogger(Es112MtmdaReceptController.class);

	Es112MtmdaReceptService es112MtmdaReceptService;

	Es112MtmdaReceptAtchService es112MtmdaReceptAtchService;

	Es112MtmdaReceptAtchTempService es112MtmdaReceptAtchTempService;

	@Inject
	public Es112MtmdaReceptController(Es112MtmdaReceptService es112MtmdaReceptService, Es112MtmdaReceptAtchService es112MtmdaReceptAtchService, Es112MtmdaReceptAtchTempService es112MtmdaReceptAtchTempService/* , WebSocket webSocket */) {
		this.es112MtmdaReceptService = es112MtmdaReceptService;
		this.es112MtmdaReceptAtchService = es112MtmdaReceptAtchService;
		this.es112MtmdaReceptAtchTempService = es112MtmdaReceptAtchTempService;
	}

	@Operation(description = "112 긴급출동 조회", responses = { @ApiResponse(responseCode = "200", description = "All list."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
//	@Permission("events/112A")
	@Permission("events/112A/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAll(@Context HttpServletRequest req) {
		Response response;

		SearchParam searchParam = null;

//		String filter = Es112MtmdaRecept.DEFAULT_FILTER;
		String filter = null;

		Object result;

		String filterJsonString;

		try {

			if (req.getParameterMap().size() > 0) {
				searchParam = new SearchParam(req, null);
			}

			if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
				filter = searchParam.getFilter();
			}

			result = es112MtmdaReceptService.findAll(searchParam);

//			filterJsonString = JsonUtil.getFilterJsonString(result, filter);
			response = Response.status(Response.Status.OK).entity(result).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "112 긴급출동 ATTACH", responses = { @ApiResponse(responseCode = "200", description = "Attach success."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
	@Path("/files/attaches")
//	@Permission("events/112A")
	@Permission("events/112A/write")
	@Consumes({ MediaType.MULTIPART_FORM_DATA })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response attachOne(@Context HttpServletRequest req, final FormDataMultiPart formDataMultiParts) {

		Response response;

		HashMap<String, String> result = new HashMap<>();

		try {

			if (isNull(formDataMultiParts)) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No files.");
			}

			List<Es112MtmdaReceptAtchTemp> fileTemporary = null;
			fileTemporary = es112MtmdaReceptAtchTempService.insert(formDataMultiParts, req);
			for (Es112MtmdaReceptAtchTemp es112MtmdaReceptAtchTemp : fileTemporary) {
				result.put("file" + String.valueOf(es112MtmdaReceptAtchTemp.getSeqNo()), es112MtmdaReceptAtchTemp.getSetKey());
			}

			response = Response.status(Status.OK).entity(result).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}
	
	@Operation(description = "112 긴급출동 ATTACH Base64 version", responses = { @ApiResponse(responseCode = "200", description = "Attach success."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
	@Path("/files/attach")
//	@Permission("events/112A")
	@Permission("events/112A/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response attachOne(@Context HttpServletRequest req, Base64Dto base64Dto) {

		Response response;

		HashMap<String, String> result = new HashMap<>();

		try {

			if (isNull(base64Dto)) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No base64 code.");
			}
			
			Es112MtmdaReceptAtchTemp fileTemporary = null;
			
			fileTemporary = es112MtmdaReceptAtchTempService.insert(base64Dto.getFile(), req);
			
			if(nonNull(fileTemporary)) {
				result.put("file1", fileTemporary.getSetKey());
			}

			response = Response.status(Status.OK).entity(result).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "112 긴급출동 UPLOAD", responses = { @ApiResponse(responseCode = "200", description = "Upload success."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
	@Path("/files/{seq}")
//	@Permission("events/112A")
	@Permission("events/112A/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response uploadOne(@PathParam("seq") Long seq, HashMap<String, String> map, @Context HttpServletRequest req) {

		Response response;

		List<Response> result = new ArrayList<>();

		try {

			if (isNull(map)) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No contents");
			}

			result = es112MtmdaReceptAtchService.transfer(seq, map, req);

			response = Response.status(Status.OK).entity(result).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}
	
	@Operation(description = "112 긴급출동 UPLOAD 매핑없음", responses = { @ApiResponse(responseCode = "200", description = "Upload success."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
	@Path("/files")
//	@Permission("events/112A")
	@Permission("events/112A/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response upload(HashMap<String, String> map, @Context HttpServletRequest req) {

		Response response;

		List<Response> result = new ArrayList<>();

		try {

			if (isNull(map)) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No contents");
			}

			result = es112MtmdaReceptAtchService.transfer(null, map, req);

			response = Response.status(Status.OK).entity(result).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	//서블릿 이동
//	@Operation(description = "if-112-001 조회", responses = { @ApiResponse(responseCode = "200", description = "if-112-001 list."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
//
//	@GET
//	@Produces({ MediaType.APPLICATION_JSON })
//	public Response findSituationAll(@Context HttpServletRequest req) {
//
//		Response response;
//
//		SearchParam searchParam = null;
//
//		String filter = Es112MtmdaRecept.DEFAULT_FILTER;
//
//		Object result;
//
//		String filterJsonString;
//
//		try {
//			// uid 확인 절차 추후 추가 필요 => service 에서 처리하도록 변경해야함
//
//			if (req.getParameterMap().size() > 0) {
//				searchParam = new SearchParam(req, null);
//			}
//
//			if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
//				filter = searchParam.getFilter();
//			}
//
//			result = es112MtmdaReceptService.findAllCasual(searchParam);
//
//			filterJsonString = JsonUtil.getFilterJsonString(result, null);
//			response = Response.status(Response.Status.OK).entity(filterJsonString).build();
//
//		} catch (Exception e) {
//			response = ErrorResponseHelper.createErrorResponse(e);
//			e.printStackTrace();
//		}
//		return response;
//	}

	@Operation(description = "112 긴급출동 개별 조회", responses = { @ApiResponse(responseCode = "200", description = "data"), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "Seq not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/{seq}")
//	@Permission(value = "events/112A"/* , allow_self = true */)
	@Permission("events/112A/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneBySeq(@PathParam("seq") Long seq) {
		Response response;

//		String filter = Es112MtmdaRecept.DEFAULT_FILTER;
//		String filter = null;

		try {

			if (seq == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}

			Es112MtmdaRecept find = es112MtmdaReceptService.getOneByReceptId(seq);

			if (find == null) {
				throw new GwanakException(Response.Status.NOT_FOUND, "data not exist.");
			}

//			String filteredJsonString = JsonUtil.getFilterJsonString(find, filter);
			response = Response.status(Response.Status.OK).entity(find).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	//서블릿 이동
//	@Operation(description = "if-112-003 작업", responses = { @ApiResponse(responseCode = "200", description = "if-112-003 success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
//	@GET
//	@Path("/setRecvNo.json")
//	@Produces({ MediaType.APPLICATION_JSON })
//	public Response task003(/*SetRecvNo setRecvNo,*/ @Context HttpServletRequest req) {
//
//		Response response;
//
//		SetRecvNoDto result;
//		
//		SearchParam searchParam = null;
//
//		try {
//
//			//			if (setRecvNo == null) {
//			//				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
//			//			}
//
//			// 이벤트 발생번호, 사건발생번호 규칙 검사 기능 필요
//			// 사건 접수 일시는 자동 생성 되므로 넣지 않아도 상관없음
//			
//			if (req.getParameterMap().size() > 0) {
//				searchParam = new SearchParam(req, null);
//			} else {
//				throw new GwanakException(Response.Status.BAD_REQUEST, "None Parameter");
//			}
//			
//			String creNo = searchParam.getCreNo();
//			String recvNo = searchParam.getRecvNo();
//			String recvYmdHms = searchParam.getRecvYmdHms();
//			String callback = searchParam.getCallback();
//			
//			if (creNo == null || recvNo == null || callback == null) {
//				throw new GwanakException(Response.Status.BAD_REQUEST, "None creNo or recvNo or callback");
//			}
//			
//			SetRecvNo setRecvNo = new SetRecvNo(creNo, recvNo, recvYmdHms);
//
//			result = es112MtmdaReceptService.task003(setRecvNo, req);
//
//			response = Response.status(Response.Status.OK).entity(result.toString(callback)).build();
//
//		} catch (Exception e) {
//			response = ErrorResponseHelper.createErrorResponse(e);
//			e.printStackTrace();
//		}
//
//		return response;
//	}

	//서블릿 이동
//	@Operation(description = "if-112-005 작업", responses = { @ApiResponse(responseCode = "200", description = "if-112-005 success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
//	@GET
//	@Path("/setFileId.json")
//	@Produces({ MediaType.APPLICATION_JSON })
//	public Response task005(/*SetFileId setFileId*/@Context HttpServletRequest req) {
//
//		Response response;
//
//		SetFileIdDto result;
//		
//		SearchParam searchParam = null;
//
//		try {
//			
//			if (req.getParameterMap().size() > 0) {
//				searchParam = new SearchParam(req, null);
//			} else {
//				throw new GwanakException(Response.Status.BAD_REQUEST, "None Parameter");
//			}
//			
//			String fileNm = searchParam.getFileNm();
//			String fileId = searchParam.getFileId();
//			String callback = searchParam.getCallback();
//			
//			if (fileNm == null || fileId == null || callback == null) {
//				throw new GwanakException(Response.Status.BAD_REQUEST, "None fileNm or fileId");
//			}
//			
//			
//			SetFileId setFileId = new SetFileId(fileNm, fileId);
//
//			// 파일명 파일 아이디 규칙 검사 필요 
//
//			result = es112MtmdaReceptService.task005(setFileId);
//
//			response = Response.status(Response.Status.OK).entity(result.toString(callback)).build();
//
//		} catch (Exception e) {
//			response = ErrorResponseHelper.createErrorResponse(e);
//			e.printStackTrace();
//		}
//
//		return response;
//
//	}

	@Operation(description = "112 긴급출동 등록", responses = { @ApiResponse(responseCode = "200", description = "data create success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
//	@Permission("events/112A")
	@Permission("events/112A/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insertTemplate(@Context HttpServletRequest req, Es112MtmdaRecept es112MtmdaRecept) {

		Response response;
		
		HttpSession session = req.getSession();
		User user = (User) session.getAttribute("LOGIN");

		try {

			if (es112MtmdaRecept == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}

			es112MtmdaRecept = es112MtmdaReceptService.rtnObject(es112MtmdaRecept);
			
			//접수담당자 번호 저장
//			es112MtmdaRecept.setReceptNm(user.getName());
//			es112MtmdaRecept.setReceptTelno(user.getPhone());
			//접수번호 지정
			String curSeq = es112MtmdaReceptAtchService.getCurSeq();
			es112MtmdaRecept.setEvtOcrNo(curSeq);
			
			es112MtmdaRecept = es112MtmdaReceptService.insert(es112MtmdaRecept, req);

			response = Response.status(Response.Status.OK).entity(es112MtmdaRecept).build();

			Boolean check = es112MtmdaReceptService.insertEvent(es112MtmdaRecept, req, true);
			if (!check) {
				es112MtmdaReceptService.insertEvent(es112MtmdaRecept, req, false);
			}
			
		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "112 긴급출동 단일 수정", responses = { @ApiResponse(responseCode = "200", description = "data update success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@PUT
	@Path("/{seq}")
//	@Permission(value = "events/112A"/* , allow_self = true, need_passwd_check = true */)
	@Permission("events/112A/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateOne(Es112MtmdaRecept es112MtmdaRecept, @PathParam("seq") Long seq) {
		Response response;
		String filter = Es112MtmdaRecept.DEFAULT_FILTER;

		try {

			if (es112MtmdaRecept == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}

			//수정일자 등록
			es112MtmdaRecept.setRgsDate(new Date());
			
			Es112MtmdaRecept updated = es112MtmdaReceptService.updateOne(seq, es112MtmdaRecept);

			String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);

			response = Response.status(Response.Status.OK).entity(filterJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	//서블릿 이동
//	@Operation(description = "if-112-002 작업", responses = { @ApiResponse(responseCode = "200", description = "if-112-002 success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
//	@GET
//	@Path("/setReceptPrcsOk.json")
//	@Produces({ MediaType.APPLICATION_JSON })
//	public Response task002(/*SetReceptPrcsOk setReceptPrcsOk*/@Context HttpServletRequest req) {
//
//		Response response;
//
//		SetReceptPrcsOkDto result;
//		
//		SearchParam searchParam = null;
//		
//		try {
//
////			if (setReceptPrcsOk == null) {
////				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
////			}
////
////			if (isNull(setReceptPrcsOk.getRetYmdHms()) || setReceptPrcsOk.getRetYmdHms().length() != 14) {
////				throw new GwanakException(Response.Status.BAD_REQUEST, "retYmdHms is null or length is invalid");
////			}
//			
//			if (req.getParameterMap().size() > 0) {
//				searchParam = new SearchParam(req, null);
//			} else {
//				throw new GwanakException(Response.Status.BAD_REQUEST, "None Parameter");
//			}
//			
//			String uuid = searchParam.getUuid();
//			String retYmdHms = searchParam.getRetYmdHms();
//			
//			if (uuid == null || retYmdHms == null) {
//				throw new GwanakException(Response.Status.BAD_REQUEST, "None uuid or retYmdHms");
//			}
//			
//			if (retYmdHms.length() != 14) {
//				throw new GwanakException(Response.Status.BAD_REQUEST, "retYmdHms is null or length is invalid");
//			}
//			
//			SetReceptPrcsOk setReceptPrcsOk = new SetReceptPrcsOk(uuid, retYmdHms);
//
//			// uid 확인 절차 추후 추가 필요
//			result = es112MtmdaReceptService.task002(setReceptPrcsOk);
//
//			response = Response.status(Response.Status.OK).entity(result).build();
//
//		} catch (Exception e) {
//			response = ErrorResponseHelper.createErrorResponse(e);
//			e.printStackTrace();
//		}
//
//		return response;
//
//	}

	@Operation(description = "119 긴급출동 다중 삭제", responses = { @ApiResponse(responseCode = "200", description = "data remove success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "404", description = "Seq not found."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@DELETE
	@Path("/{seq_list}")
//	@Permission("events/112A")
	@Permission("events/112A/write")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteSms(@PathParam("seq_list") String list) {

		Response response;
		String[] seqList = list.split(",");

		try {

			if (seqList.length == 0) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "Invalid request.");
			}

			es112MtmdaReceptService.delete(seqList);

			response = Response.status(Response.Status.OK).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "112 긴급출동 사진 routing", responses = { @ApiResponse(responseCode = "200", description = "image routing."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
//	@Permission("events/112A")
	@Permission("events/112A/read")
	@Path("/files/routing/{file_name}")
	@Produces({"application/json; charset=utf8"})
	public Response RoutingFile(@Context HttpServletRequest req, @PathParam("file_name") String name) {

		Response response = null;
		
		try {

			if (name.equals(null)) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "None fileName.");
			}

			java.nio.file.Path fileSourceLocation = Paths.get(AppConfig.getProperties().getProperty("uploadSmartCityDirectory").trim() + "/").toAbsolutePath().normalize();
			
			java.nio.file.Path filePath = fileSourceLocation.resolve(name).normalize();
			
			File file = new File(filePath.toUri());
			
			String contentType = req.getServletContext().getMimeType(file.getAbsolutePath());

			ResponseBuilder rBuild = Response.ok(file, MediaType.valueOf(contentType));
			rBuild.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + URLEncoder.encode(name, "UTF-8") + "\"");
			response = rBuild.build();
			return response;
		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

}
