package org.eclipse.dex.server.demo.filters;
import java.io.IOException;

import javax.inject.Inject;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.ApiAccessLog;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.ApiAcessLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApiAuthFilter implements Filter {
	private static final Logger LOG = LoggerFactory.getLogger(ApiAuthFilter.class);

	private ServletContext context;

	@Inject
	private HttpSession session;

	private ApiAcessLogRepository repository = RepositoryInterceptor.generateRepository(ApiAcessLogRepository.class);

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		this.context = filterConfig.getServletContext();
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

//		if (!((HttpServletRequest) request).getHeader("Accept").contains("application/json")) {
//			chain.doFilter(request, response);
//		} else {

			String message = null;
			String pathInfo = ((org.eclipse.jetty.server.Request) request).getPathInfo();
			
			if(pathInfo == null) {
				String condition = ((HttpServletRequest) request).getRequestURI();
				pathInfo = AppConfig.getProperties().getProperty("targetApi").contains(condition) ? condition : null;
			}
			
			try {

//				LOG.info("ApiAuthFilter request getPathInfo " + ((HttpServletRequest) request).getPathInfo());
				LOG.info("ApiAuthFilter request getPathInfo " + pathInfo);


				if (!"dev".equals(AppConfig.getProperties().getProperty("devMode").toString())) {

					// root 및 /auth/login, /auth/logout 의 경우는 무시
					if (!((HttpServletRequest) request).getMethod().equalsIgnoreCase("options") 
							&& !"/".equalsIgnoreCase(((org.eclipse.jetty.server.Request) request).getOriginalURI())
							&& (pathInfo == null || (!"/users/login".equalsIgnoreCase(pathInfo) 
									&& !"/users/logout".equalsIgnoreCase(pathInfo) 
									&& !"/users/login/restore".equalsIgnoreCase(pathInfo) 
									&& !"/users/find-id".equalsIgnoreCase(pathInfo) 
									&& !"/users/reset-password".equalsIgnoreCase(pathInfo) 
									&& !"/users/register".equalsIgnoreCase(pathInfo) 
									&& !"/files".equalsIgnoreCase(pathInfo) 
									&& !"/swagger".equalsIgnoreCase(pathInfo)
									&& !"/cameras".equalsIgnoreCase(pathInfo) 
									&& !"/events/hierarchies".equalsIgnoreCase(pathInfo) 
									&& ! pathInfo.toLowerCase().startsWith("/texts/forms") 
									&& !"/getSituationList.json".equalsIgnoreCase(pathInfo) 
									&& !"/setReceptPrcsOk.json".equalsIgnoreCase(pathInfo) 
									&& !"/setRecvNo.json".equalsIgnoreCase(pathInfo) 
									&& !"/setFileId.json".equalsIgnoreCase(pathInfo)))) {

						if (session == null) {
							session = ((HttpServletRequest) request).getSession(false);
							if (session == null || session.getAttribute("LOGIN") == null) {
								message = "Please Login.....";
								LOG.error("ApiAuthFilter error : " + message);

								String paramMap = request.getParameterMap().toString();

								repository.insert(new ApiAccessLog(HttpServletResponse.SC_UNAUTHORIZED, ((org.eclipse.jetty.server.Request) request).getPathInfo(), null, ((HttpServletRequest) request).getMethod(), request.getRemoteAddr(), request.getRemotePort(), paramMap, null, ((HttpServletRequest) request).getQueryString(), null, message));

								((HttpServletResponse) response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
								response.getWriter().append(message).flush();
								return;
							}
						}
					}
				}
				
				chain.doFilter(request, response);

			} catch (Exception e) {
				e.printStackTrace();
				LOG.error(e.getMessage());
			}
//		}
	}

	@Override
	public void destroy() {
		// TODO Auto-generated method stub

	}
}