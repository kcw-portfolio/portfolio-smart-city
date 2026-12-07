package org.eclipse.dex.server.demo.config;

import javax.validation.ConstraintViolationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;

/*
 * If the @Provider annotation is not attached, you must register it manually.
 * Ex. register(JerseyValidationExceptionMapper.class);
 * https://eclipse-ee4j.github.io/jersey.github.io/documentation/latest/user-guide.html
 */
@Provider
public class JerseyValidationExceptionOverride implements ExceptionMapper<ConstraintViolationException> {
 
	@Context
	private UriInfo uriInfo;
	
    @Override
    public Response toResponse(ConstraintViolationException exception) { 	    	
        return ErrorResponseHelper.createErrorResponse(exception, uriInfo);
    }
}