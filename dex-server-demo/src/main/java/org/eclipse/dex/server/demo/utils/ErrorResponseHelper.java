package org.eclipse.dex.server.demo.utils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ws.rs.ClientErrorException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;

import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.glassfish.jersey.server.validation.ValidationError;
import org.glassfish.jersey.server.validation.internal.ValidationHelper;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

public class ErrorResponseHelper {
	
	public static Response createErrorResponse(Exception exception) {			
		ErrorResponseMessage msg = new ErrorResponseMessage(exception);		
		return Response.status(msg.getStatus()).entity(msg).build();
	}
	
	public static Response createErrorResponse(Exception exception, UriInfo uriInfo) {	 	
		ErrorResponseMessage msg = new ErrorResponseMessage(exception, uriInfo);		
		ResponseBuilder rb = Response.status(msg.getStatus());
		
		if(msg.getContentType() != null) {
			rb.type(msg.getContentType());
		}
    	return rb.entity(msg).build();
	}

	public static class ErrorResponseMessage { 
		
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
		Date timeStamp;
		
		int status;
		
		String error;
		
		String message;
		
		@JsonInclude(Include.NON_EMPTY)
		Object detailMessages;
		
		@JsonInclude(Include.NON_EMPTY)
		String path;	
		
		@JsonIgnore
		String contentType;
		
		ErrorResponseMessage(Exception exception){
			if(exception instanceof GwanakException) {
				GwanakException gwanakException = (GwanakException)exception;
				this.status = gwanakException.getStatus().getStatusCode();
				this.error = gwanakException.getStatus().toString();
				this.message = gwanakException.getMessage();
				
			} else {
				this.status = Status.INTERNAL_SERVER_ERROR.getStatusCode();
				this.error = Status.INTERNAL_SERVER_ERROR.toString();
				this.message = exception.getMessage();
			}			
			
			this.timeStamp = new Date();
		}
		
		ErrorResponseMessage(int status, String error, String message, String path){
			this.timeStamp = new Date();
			
			this.status = status;
			this.error = error;
			this.message = message;				
		}

		public ErrorResponseMessage(Exception exception, UriInfo uriInfo) { 			
	    	
	    	this.path = uriInfo.getPath();	 	    	
	    	this.timeStamp = new Date();
	    	
	    	if(exception instanceof javax.validation.ConstraintViolationException) {
	    		setConstraintViolationExceptionMessage((javax.validation.ConstraintViolationException)exception);
	    	}else if(exception instanceof GwanakException) {
	    		setGwanakExceptionMessage((GwanakException)exception);
	    	}else if(exception instanceof ClientErrorException) {
	    		this.status = ((ClientErrorException)exception).getResponse().getStatus();
	    		this.message = exception.getMessage();
	    		this.error = Status.fromStatusCode(status).toString();
	    	    this.detailMessages = ((ClientErrorException)exception).getResponse().getStatusInfo();
	    	    
	    	    this.contentType = MediaType.APPLICATION_JSON;
	    	}
	    	else {
	    		this.status = Status.INTERNAL_SERVER_ERROR.getStatusCode();
				this.error = Status.INTERNAL_SERVER_ERROR.toString();
				this.message = exception.getMessage();
	    	}	   
	    	
	    	if(this.message == null && exception.getCause() != null ) {
	    		this.message = exception.getCause().getMessage();
	    	}
		}

		public Date getTimeStamp() {
			return timeStamp;
		}

		public void setTimeStamp(Date timeStamp) {
			this.timeStamp = timeStamp;
		}

		public int getStatus() {
			return status;
		}

		public void setStatus(int status) {
			this.status = status;
		}

		public String getError() {
			return error;
		}

		public void setError(String error) {
			this.error = error;
		}

		public String getMessage() {
			return message;
		}

		public void setMessage(String message) {
			this.message = message;
		}

		public Object getDetailMessages() {
			return detailMessages;
		}

		public void setDetailMessages(Object detailMessages) {
			this.detailMessages = detailMessages;
		}

		public String getPath() {
			return path;
		}

		public void setPath(String path) {
			this.path = path;
		}			
		
		public String getContentType() {
			return contentType;
		}

		public void setContentType(String contentType) {
			this.contentType = contentType;
		}

		private void setConstraintViolationExceptionMessage(javax.validation.ConstraintViolationException exception) {
			this.status = Status.BAD_REQUEST.getStatusCode();
	    	this.error = Status.BAD_REQUEST.toString();
	    	this.message = "Request ConstraintViolationException.";
	    	
	    	List<ValidationError> errors = ValidationHelper.constraintViolationToValidationErrors(exception);	
	    	
	    	List<Map<String, Object>> msgs = new ArrayList<Map<String, Object>>();
	    	Map<String,Object> temp;	    	
	    	
	    	for(ValidationError error : errors) {	    
	    		temp = new HashMap<String,Object>(); 
	    		
	    		temp.put("message", error.getMessage());
	    		temp.put("invalidValue", error.getInvalidValue());    		
	    		
	    		msgs.add(temp);
	    	}	
	    	
	    	this.detailMessages = msgs;
		}
		
		private void setGwanakExceptionMessage(GwanakException exception) {
			this.status = exception.getStatus().getStatusCode();
			this.error = exception.getStatus().toString();
			this.message = exception.getMessage();	    	
		}
		
		private void setInternalExceptionMessage(Exception exception) {
			this.status = Status.INTERNAL_SERVER_ERROR.getStatusCode();
			this.error = Status.INTERNAL_SERVER_ERROR.toString();
			this.message = exception.getMessage();
		}
	}
	
}
