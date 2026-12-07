package org.eclipse.dex.server.demo.smartcity.base.controllers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetFileId;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetFileId.SetFileIdDto;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchTempService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptService;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SetFileIdServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;

	private static final Logger LOG = LoggerFactory.getLogger(SetRecvNoServlet.class);

	Es112MtmdaReceptService es112MtmdaReceptService = new Es112MtmdaReceptService();
	Es112MtmdaReceptAtchService es112MtmdaReceptAtchService = new Es112MtmdaReceptAtchService();
	Es112MtmdaReceptAtchTempService es112MtmdaReceptAtchTempService = new Es112MtmdaReceptAtchTempService();

	String filterJsonString;
	SearchParam searchParam = null;
	SetFileIdDto result;

	@Override
	@Permission("events/112A/write")
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		try {
			
			if (req.getParameterMap().size() > 0) {
				searchParam = new SearchParam(req, null);
			} else {
				resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "None Parameter");
			}
			
			String fileNm = searchParam.getFileNm();
			String fileId = searchParam.getFileId();
			String callback = searchParam.getCallback();
			
			if (fileNm == null || fileId == null || callback == null) {
				resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "None fileNm or fileId");
			}
			
			
			SetFileId setFileId = new SetFileId(fileNm, fileId);

			// 파일명 파일 아이디 규칙 검사 필요 

			result = es112MtmdaReceptService.task005(setFileId);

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
