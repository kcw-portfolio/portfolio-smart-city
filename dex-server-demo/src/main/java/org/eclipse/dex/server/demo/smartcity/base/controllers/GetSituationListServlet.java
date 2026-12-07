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
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaRecept;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchTempService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptService;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetSituationListServlet extends HttpServlet {
	
    private static final Logger LOG = LoggerFactory.getLogger(GetSituationListServlet.class);
    
	Es112MtmdaReceptService es112MtmdaReceptService = new Es112MtmdaReceptService();
	Es112MtmdaReceptAtchService es112MtmdaReceptAtchService = new Es112MtmdaReceptAtchService();
	Es112MtmdaReceptAtchTempService es112MtmdaReceptAtchTempService = new Es112MtmdaReceptAtchTempService();
    
//    private final Gson gson;

	@Override
	@Permission("events/112A/write")
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		
		SearchParam searchParam = null;
		String filter = Es112MtmdaRecept.DEFAULT_FILTER;
		String filterJsonString;
		Object result;
		
		try {
			
			if (req.getParameterMap().size() > 0) {
				searchParam = new SearchParam(req, null);
			}

			if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
				filter = searchParam.getFilter();
			}
			
			//uid 확인 절차 삽입
			if (searchParam.getUid() == null || !AppConfig.getProperties().get("uid").equals(searchParam.getUid())) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "uid is null or uid is incorrect");
			}

			result = es112MtmdaReceptService.findAllCasual(searchParam);

			filterJsonString = JsonUtil.getFilterJsonString(result, null);
			
            resp.setContentType("application/json");
            resp.getOutputStream().write(filterJsonString.getBytes(StandardCharsets.UTF_8));
            resp.setStatus(HttpServletResponse.SC_OK);

		} catch (Exception e) {
			LOG.info(e.getMessage());
		}
		return;
	}
	
}
