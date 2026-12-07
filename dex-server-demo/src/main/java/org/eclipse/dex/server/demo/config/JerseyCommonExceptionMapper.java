package org.eclipse.dex.server.demo.config;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/*
 * If the @Provider annotation is not attached, you must register it manually.
 * Ex. register(JerseyValidationExceptionMapper.class);
 * https://eclipse-ee4j.github.io/jersey.github.io/documentation/latest/user-guide.html
 * Request Body example : @Valid @ConvertGroup(to=CreateValidation.class) HierarchyGroup
 */
@Provider
public class JerseyCommonExceptionMapper implements ExceptionMapper<Exception> {
 
	private static final Logger LOG = LoggerFactory.getLogger(JerseyCommonExceptionMapper.class);
	
	@Context
	private UriInfo uriInfo;
	
    @Override
    public Response toResponse(Exception exception) { 	
    	
    	LOG.error("Jersey Error : {}", exception.getMessage());
    	exception.printStackTrace();    
    	
        return ErrorResponseHelper.createErrorResponse(exception, uriInfo);
    }
}