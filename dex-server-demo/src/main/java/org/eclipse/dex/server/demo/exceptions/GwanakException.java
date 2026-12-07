package org.eclipse.dex.server.demo.exceptions;

import javax.ws.rs.core.Response;

public class GwanakException extends RuntimeException {
	private Response.Status status;
	
	public GwanakException(String message) {
		super(message);		
	}
	
	public GwanakException(Exception cause) {
		super(cause);		
	}
	
	public GwanakException(Response.Status status) {		
		this.status = status;
	}
	
	public GwanakException(Response.Status status, Exception e) {		
		this(e);
		this.status = status;
	}
	
	public GwanakException(Response.Status status, String message) {	
		super(message);
		this.status = status;						
	}
	
	public GwanakException(Response.Status status, ApiErrorMessage message) {			
		this(status, message.toString());		
	}

	public Response.Status getStatus() {
		return status;
	}

	public void setStatus(Response.Status status) {
		this.status = status;
	}

}
