package org.eclipse.dex.server.demo.smartcity.base.controllers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetRecvNo;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetRecvNo.SetRecvNoDto;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchTempService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptService;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SetRecvNoServlet extends HttpServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private static final Logger LOG = LoggerFactory.getLogger(SetRecvNoServlet.class);

	Es112MtmdaReceptService es112MtmdaReceptService = new Es112MtmdaReceptService();
	Es112MtmdaReceptAtchService es112MtmdaReceptAtchService = new Es112MtmdaReceptAtchService();
	Es112MtmdaReceptAtchTempService es112MtmdaReceptAtchTempService = new Es112MtmdaReceptAtchTempService();

	SearchParam searchParam = null;
	SetRecvNoDto result;

	@Override
	@Permission("events/112A/write")
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		try {

			//		if (setRecvNo == null) {
			//				throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
			//			}

			// 이벤트 발생번호, 사건발생번호 규칙 검사 기능 필요
			// 사건 접수 일시는 자동 생성 되므로 넣지 않아도 상관없음

			if (req.getParameterMap().size() > 0) {
				searchParam = new SearchParam(req, null);
			} else {
				resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "None Parameter");
			}

			String creNo = searchParam.getCreNo();
			String recvNo = searchParam.getRecvNo();
			String recvYmdHms = searchParam.getRecvYmdHms();
			String callback = searchParam.getCallback();

			if (creNo == null || recvNo == null || callback == null) {
				resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "None creNo or recvNo or callback");
			}

			SetRecvNo setRecvNo = new SetRecvNo(creNo, recvNo, recvYmdHms);

			result = es112MtmdaReceptService.task003(setRecvNo, req);

			//			response = Response.status(Response.Status.OK).entity(result.toString(callback)).build();

			resp.setContentType("application/json");
			resp.getOutputStream().write(result.toString(callback).getBytes(StandardCharsets.UTF_8));
			resp.setStatus(HttpServletResponse.SC_OK);

		} catch (Exception e) {
			//			response = ErrorResponseHelper.createErrorResponse(e);
			e.printStackTrace();
		}

		return;
	}

}
