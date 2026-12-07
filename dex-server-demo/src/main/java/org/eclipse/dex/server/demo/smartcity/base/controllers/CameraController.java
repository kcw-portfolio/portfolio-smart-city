package org.eclipse.dex.server.demo.smartcity.base.controllers;

import java.util.Date;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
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

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.Camera;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.smartcity.base.services.CameraService;
import org.eclipse.dex.server.demo.smartcity.module.util.Util;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "camera")
@Path("/cameras")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class CameraController {

	private static final Logger LOG = LoggerFactory.getLogger(CameraController.class);

	private CameraService cameraService;
	private String vmsIp;
	private String vmsPort;

	@Inject
	public CameraController(CameraService cameraService) {
		this.cameraService = cameraService;
		this.vmsIp = AppConfig.getProperties().getProperty("vmsIp").trim();
		this.vmsPort = AppConfig.getProperties().getProperty("vmsPort").trim();
	}
	
	@Operation(description = "카메라 고유번호 조회", responses = { @ApiResponse(responseCode = "200", description = "device id check"),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/ids/exists/{id}")
//	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.TEXT_PLAIN })
	public Boolean exist(@PathParam("id") String id) {
		
		if(id == null || id.equals("")) {
			throw new GwanakException(Response.Status.BAD_REQUEST, "id none");
		}
		
		return cameraService.existId(id);
	}

	@Operation(description = "카메라 전체 조회", responses = { @ApiResponse(responseCode = "200", description = "All list."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
//	@Permission("user/account/read")
//	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findAll(@Context HttpServletRequest req) {
		Response response;

		SearchParam searchParam = null;

		String filter = Camera.DEFAULT_FILTER;

		Object result;

		String filterJsonString;

		try {

			if (req.getParameterMap().size() > 0) {
				searchParam = new SearchParam(req, null);
			}

			if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
				filter = searchParam.getFilter();
			}

			result = cameraService.findAll(searchParam);

			filterJsonString = JsonUtil.getFilterJsonString(result, filter);
			response = Response.status(Response.Status.OK).entity(filterJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "카메라 개별 조회", responses = { @ApiResponse(responseCode = "200", description = "data"),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "404", description = "Seq not found."),
			@ApiResponse(responseCode = "500", description = "Internal server error.") })
	@GET
	@Path("/{seq}")
//	@Permission(value = "user/account/read"/* , allow_self = true */)
//	@Permission("events/112A/read,events/112B/read,events/119F/read,events/DSC/read,events/DUC/read")
	@Produces({ MediaType.APPLICATION_JSON })
	public Response findOneBySeq(@PathParam("seq") Long seq) {
		Response response;

		String filter = Camera.DEFAULT_FILTER;

		try {

			if (seq == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}

			Camera find = cameraService.findOneBySeq(seq);

			if (find == null) {
				throw new GwanakException(Response.Status.NOT_FOUND, "data not exist.");
			}

			String filteredJsonString = JsonUtil.getFilterJsonString(find, filter);
			response = Response.status(Response.Status.OK).entity(filteredJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "카메라 등록", responses = {
			@ApiResponse(responseCode = "200", description = "data create success."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
//	@Permission("user/account/write")
	@Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public Response insertOne(Camera camera) {

		Response response;

		String filter = Camera.DEFAULT_FILTER;

		try {

			if (camera == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}
			
			camera.setUseClass(1);
			camera.setInserted(new Date());
			
			// Regist DB
			Camera inserted = cameraService.insertOne(camera);
			if (inserted != null) {
				
				// rtsp://192.168.3.200:558/LiveChannel/3/media.smp/profile=4
				String sourceUrl = String.format("rtsp://%s:%s@%s:558/LiveChannel/%d/media.smp/profile=%d", camera.getId(), camera.getPassword(), camera.getNvrIp(), camera.getChannel(), 4);
				inserted.setSourceUrl(sourceUrl);
				
				String vmsJsonString = JsonUtil.getFilterJsonString(inserted, filter);
				String httpVmsDest = "http://" + vmsIp + ":" + vmsPort;
				
				// Execute Stream
				String vmsRegAddr = httpVmsDest + "/api/camera";
				String vmsRegResult = Util.requestAPI("POST", vmsRegAddr, vmsJsonString);
				
				int mjpegBasePort = Integer.parseInt(AppConfig.getProperties().getProperty("mjpegBasePort").trim());
				int mjpegPort = (int) (mjpegBasePort + inserted.getSeq());
				
				String streamUrl = "https://" + vmsIp + ":443/" + inserted.getSeq();
				
				inserted.setStreamUrl(streamUrl);
				cameraService.updateOne(inserted.getSeq(), inserted);
				
			}
			String filterJsonString = JsonUtil.getFilterJsonString(inserted, filter);
			response = Response.status(Response.Status.OK).entity(filterJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}
		return response;
	}

	@Operation(description = "카메라 단일 수정", responses = {
			@ApiResponse(responseCode = "200", description = "data update success."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.") })
	@PUT
	@Path("/{seq}")
//	@Permission(value = "user/account/write"/* , allow_self = true, need_passwd_check = true */)
	@Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateCamera(Camera camera, @PathParam("seq") Long seq) {
		Response response;
		String filter = Camera.DEFAULT_FILTER;

		try {
			
			if (camera == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}
			
			camera.setSeq(seq);
			camera.setUpdated(new Date());
			
			// Regist DB
			// rtsp://192.168.3.200:558/LiveChannel/3/media.smp/profile=4
			String sourceUrl = String.format("rtsp://%s:%s@%s:558/LiveChannel/%d/media.smp/profile=%d", camera.getId(), camera.getPassword(), camera.getNvrIp(), camera.getChannel(), 4);
			camera.setSourceUrl(sourceUrl);
			
			String vmsJsonString = JsonUtil.getFilterJsonString(camera, filter);
			String httpVmsDest = "http://" + vmsIp + ":" + vmsPort;

			// Update Stream
			String vmsRegAddr = httpVmsDest + "/api/camera";
			String vmsRegResult = Util.requestAPI("PUT", vmsRegAddr, vmsJsonString);
			
			int mjpegBasePort = Integer.parseInt(AppConfig.getProperties().getProperty("mjpegBasePort").trim());
			int mjpegPort = (int) (mjpegBasePort + seq);
			
			// http와 https 분기 DB 저장로직 필요
			/** http
			String streamUrl = "http://" + vmsIp + ":" + mjpegPort + "/" + seq + ".mjpeg";
			*/
			/** https */
			String streamUrl = "https://" + vmsIp + ":443/" + seq;
			
			camera.setStreamUrl(streamUrl);
			Camera updated = cameraService.updateOne(seq, camera);

			String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);

			response = Response.status(Response.Status.OK).entity(filterJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}
	
	@Operation(description = "카메라 단일 수정", responses = {
			@ApiResponse(responseCode = "200", description = "data update success."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.") })
	@PUT
	@Path("/{seq}/status")
//	@Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateCameraStatus(Camera camera, @PathParam("seq") Long seq) {
		Response response;
		String filter = Camera.DEFAULT_FILTER;

		try {
			
			if (camera == null) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			}
			
			Camera updated = cameraService.updateOne(seq, camera);

			String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);

			response = Response.status(Response.Status.OK).entity(filterJsonString).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

	@Operation(description = "카메라 다중 삭제", responses = {
			@ApiResponse(responseCode = "200", description = "Sms template remove success."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "404", description = "Seq not found."),
			@ApiResponse(responseCode = "500", description = "Internal server error.") })
	@DELETE
	@Path("/{seq_list}")
//	@Permission("user/account/delete")
	@Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write")
	@Consumes(MediaType.TEXT_PLAIN)
	@Produces({ MediaType.APPLICATION_JSON })
	public Response deleteCamera(@PathParam("seq_list") String list) {

		Response response;
		String[] seqList = list.split(",");

		try {

			if (seqList.length == 0) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "Invalid request.");
			}

			cameraService.delete(seqList);
			
			// Regist DB
			String vmsIp = AppConfig.getProperties().getProperty("vmsIp").trim();
			String vmsPort = AppConfig.getProperties().getProperty("vmsPort").trim();
			String httpVmsDest = "http://" + vmsIp + ":" + vmsPort;

			// Delete Stream
			String vmsRegAddr = httpVmsDest + "/api/camera/" + list;
			String vmsRegResult = Util.requestAPI("DELETE", vmsRegAddr, null);

			response = Response.status(Response.Status.OK).build();

		} catch (Exception e) {
			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return response;
	}

}
