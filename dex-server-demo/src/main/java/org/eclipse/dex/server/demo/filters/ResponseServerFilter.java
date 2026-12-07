package org.eclipse.dex.server.demo.filters;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.core.Context;
import javax.ws.rs.ext.Provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
public class ResponseServerFilter implements ContainerResponseFilter {

	private static final Logger LOG = LoggerFactory.getLogger(ResponseServerFilter.class);
	
	@Context
    HttpServletResponse response;
	
	@Override
	public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext)
			throws IOException {

		String host=requestContext.getUriInfo().getRequestUri().getHost();
		int port=requestContext.getUriInfo().getRequestUri().getPort();
		String origin= "*";
		
		if(requestContext.getHeaders().getFirst("Origin") != null) {
			origin = requestContext.getHeaders().getFirst("Origin");
		}
		
		LOG.debug("origin " + origin);
		
		responseContext.getHeaders().add("Access-Control-Allow-Credentials", true);		
		responseContext.getHeaders().add("Access-Control-Allow-Origin", origin);		
		
		if(response.getHeader("Set-Cookie") != null && "https".equals(requestContext.getUriInfo().getRequestUri().getScheme())) {
			response.setHeader("Set-Cookie", String.format("%s; %s", response.getHeader("Set-Cookie"), "SameSite=None"));			
		}		
	}
}