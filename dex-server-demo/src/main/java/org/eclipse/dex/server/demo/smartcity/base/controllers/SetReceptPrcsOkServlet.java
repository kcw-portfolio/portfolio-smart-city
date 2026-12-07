package org.eclipse.dex.server.demo.smartcity.base.controllers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetReceptPrcsOk;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetReceptPrcsOk.SetReceptPrcsOkDto;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchTempService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SetReceptPrcsOkServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private static final Logger LOG = LoggerFactory.getLogger(SetRecvNoServlet.class);

	Es112MtmdaReceptService es112MtmdaReceptService = new Es112MtmdaReceptService();
	Es112MtmdaReceptAtchService es112MtmdaReceptAtchService = new Es112MtmdaReceptAtchService();
	Es112MtmdaReceptAtchTempService es112MtmdaReceptAtchTempService = new Es112MtmdaReceptAtchTempService();

	String filterJsonString;
	SearchParam searchParam = null;
	SetReceptPrcsOkDto result;

	@Override
	@Permission("events/112A/write")
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		try {

			//						if (setReceptPrcsOk == null) {
			//							throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			//						}
			//
			//						if (isNull(setReceptPrcsOk.getRetYmdHms()) || setReceptPrcsOk.getRetYmdHms().length() != 14) {
			//							throw new GwanakException(Response.Status.BAD_REQUEST, "retYmdHms is null or length is invalid");
			//						}

			if (req.getParameterMap().size() > 0) {
				searchParam = new SearchParam(req, null);
			} else {
				resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "None Parameter");
			}

			String uuid = searchParam.getUuid();
			String retYmdHms = searchParam.getRetYmdHms();

			if (uuid == null || retYmdHms == null) {
				resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "None uuid or retYmdHms");
			}

			if (retYmdHms.length() != 14) {
				resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "retYmdHms is null or length is invalid");
			}
			
			//uuid 확인 절차 삽입
			if (searchParam.getUuid() == null || !AppConfig.getProperties().get("uuid").equals(searchParam.getUuid())) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "uuid is null or uuid is incorrect");
			}

			SetReceptPrcsOk setReceptPrcsOk = new SetReceptPrcsOk(uuid, retYmdHms);

			// uid 확인 절차 추후 추가 필요
			result = es112MtmdaReceptService.task002(setReceptPrcsOk);
			
			filterJsonString = JsonUtil.getFilterJsonString(result, null);

			resp.setContentType("application/json");
			resp.getOutputStream().write(filterJsonString.getBytes(StandardCharsets.UTF_8));
			resp.setStatus(HttpServletResponse.SC_OK);

		} catch (Exception e) {
//			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return;
	}

}
