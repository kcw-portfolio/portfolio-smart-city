package org.eclipse.dex.server.demo.filters;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Map;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.Provider;

import org.eclipse.dex.server.demo.db.models.ApiAccessLog;
import org.eclipse.dex.server.demo.db.models.LogApis;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.ApiAcessLogRepository;
import org.eclipse.dex.server.demo.repositories.LogApisRepository;
import org.eclipse.dex.server.demo.services.TemporaryFileService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper.ErrorResponseMessage;
import org.eclipse.dex.server.demo.utils.NetWorkUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import ua_parser.Client;
import ua_parser.Parser;

@Provider
public class ApiAuthResponseFilter implements ContainerResponseFilter
{

	private static final Logger LOG = LoggerFactory.getLogger(ApiAuthResponseFilter.class);	
	
	@Context
	private ResourceInfo resourceInfo;
	
	@Context
    HttpServletRequest request;
	
	@Context
    HttpServletResponse response;
	
	@Inject
	private ApiAuthService apiAuthService;
	
	@Inject
	private UriInfo uriInfo;
	
	private ApiAcessLogRepository repository = RepositoryInterceptor.generateRepository(ApiAcessLogRepository.class);
	private LogApisRepository logRepository = RepositoryInterceptor.generateRepository(LogApisRepository.class);

	@Override
	public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext)
			throws IOException {
		
		Method resourceMethod = resourceInfo.getResourceMethod();
		Operation annotation = null;
		String errMsg = null, apiDesc = null, reqBody = null;		
		Object respEntity = responseContext.getEntity();
		
		if(resourceMethod != null) {
			annotation = resourceMethod.getAnnotation(Operation.class);			
			
			if(annotation != null) {
				apiDesc = annotation.description();					
			}
		}
		
		reqBody = (String) requestContext.getProperty("body");
		
		if(respEntity != null) {
			if(respEntity instanceof ErrorResponseMessage) {
				errMsg = ((ErrorResponseMessage)respEntity).getMessage();	
			}else if(reqBody == null && respEntity instanceof Map && ((Map)respEntity).containsKey("file_name") ) {
				reqBody = String.format("%s : %s", TemporaryFileService.RESPONSE_FILENAME_KEY, ((Map)respEntity).get("file_name"));
			}					
		}		

		HttpSession httpSession = request.getSession(false);
		User loginUser = null;
		
		if(httpSession != null && httpSession.getAttribute("LOGIN") != null) {
			loginUser = (User) httpSession.getAttribute("LOGIN");
		} else {
			loginUser = (User) request.getAttribute("INFO");
		}
		
		String pathParams = uriInfo.getPathParameters().isEmpty() ? null : uriInfo.getPathParameters().toString();
		
		String preSearch = "";
		
		MultivaluedMap<String,String> map = uriInfo.getQueryParameters();
		
		Iterator<String> keys = map.keySet().iterator(); 
		
		while(keys.hasNext()){
			String key = keys.next();
			if(isNull(map.get(key))) {
				continue;
			} else {
				preSearch+=map.get(key) + "&";
			}
		}
		
		preSearch = "".equals(preSearch) ? preSearch.replace("{","").replace("}", "").replace("[","").replace("]","") : "";
		String search = "".equals(preSearch) ? null : (preSearch.startsWith("_") ? null : "?"+ preSearch);
	
		repository.insert(new ApiAccessLog(responseContext.getStatus(), uriInfo.getPath(), 
				loginUser,	request.getMethod(), request.getRemoteAddr(), request.getRemotePort(), reqBody, 
						pathParams, search, apiDesc, errMsg));		
		
		String ip = NetWorkUtils.getClientIp(request);
		String userAgents = request.getHeader("user-agent");
		Parser parser;
		parser = new Parser();
		Client client = parser.parse(userAgents);
		String os = client.os.family.toLowerCase();
		String osVersion = client.os.major + (nonNull(client.os.minor) ? "."+client.os.minor:"");
		String browser = client.userAgent.family.toLowerCase();
		String browserVersion = client.userAgent.major + (nonNull(client.userAgent.minor) ? "."+client.userAgent.minor:"");
		String id = nonNull(loginUser) ? loginUser.getId() : null;
		String name = nonNull(loginUser) ? loginUser.getName() : null;
		String path = nonNull(uriInfo.getPath()) ? "/"+uriInfo.getPath() : null;
		String method = request.getMethod();
		
//		if (!"options".equalsIgnoreCase(method) || !"/logs/apis".equalsIgnoreCase(path)) {
//			logRepository.insert(new LogApis(method, path, search,
//					reqBody, responseContext.getStatus(), ip,
//					id, name, null, os, osVersion, browser, browserVersion));
//		}
		
		request.setAttribute("INFO", null);

	}	

}