package org.eclipse.dex.server.demo.filters;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.Provider;

import org.apache.commons.io.IOUtils;
import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.glassfish.jersey.message.internal.ReaderWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
public class ApiAuthRequestFilter implements ContainerRequestFilter
{
	private static final Logger LOG = LoggerFactory.getLogger(ApiAuthRequestFilter.class);	
	private static final String MEDIA_TYPE_MULTIPART = "multipart";
	
	@Context
	private ResourceInfo resourceInfo;
	
	@Context
    HttpServletRequest request;
	
	@Inject
	private ApiAuthService apiAuthService;
	
	@Inject
	private UriInfo uriInfo;
	
	@Context
	private HttpSession session;

	@Override
	public void filter(ContainerRequestContext requestContext) throws IOException {
		boolean result = false;
		String message = null;
		
		try {						
			Permission annotation = resourceInfo.getResourceMethod().getAnnotation(Permission.class);
			if(!"dev".equals(AppConfig.getProperties().getProperty("devMode").toString())) {	
				result = annotation != null ? apiAuthService.authentication(requestContext, request, resourceInfo) : true;			
				
				if(!result) {				
					requestContext.abortWith(Response.status(Status.FORBIDDEN).build());
					return;			
				}		
				
				if(requestContext.getMediaType() != null && !MEDIA_TYPE_MULTIPART.equals(requestContext.getMediaType().getType())) {					
					requestContext.setProperty("body", getEntityBody(requestContext));		
				}				
			}
		}catch (Exception e) {
			e.printStackTrace();
			message = e.getMessage();
			requestContext.abortWith(Response.status(Status.INTERNAL_SERVER_ERROR).entity(message).build());
			return;
		}		
	}	
	
	private String getEntityBody(ContainerRequestContext requestContext) throws IOException 
    {			
		byte[] requestEntity = IOUtils.toByteArray(requestContext.getEntityStream());		
	
		String payload = IOUtils.toString(requestEntity, "UTF-8");		
		requestContext.setEntityStream(new ByteArrayInputStream(requestEntity));
		
		return payload;
    }
}