package org.eclipse.dex.server.demo.exceptions;

import java.util.Arrays;

public enum ApiErrorMessage {
	BAD_REQUEST_EMPTY("Empty request."),
	BAD_REQUEST_MISS_ATTR("Some attribute values are missing from the request."),
	BAD_REQUEST_TARGET_INVALID_PARAMETER("An invalid parameter exists in the request."),
	BAD_REQUEST_TARGET_NOT_EXIST("Target not exist."),
	BAD_REQUEST_TARGET_IMPOSSIBLE("Impossible."),
	BAD_REQUEST_AUTH_INSUFFICIENT_TARGET("The user's privileges are insufficient to control the target."),
	BAD_REQUEST_DUPLICATE_PARAMETER("Duplicate parameter.");
	
	private String msg;
	
	private Object[] args;
	
	private static final String PARAM_FORMAT = "%s. %s";
	
	ApiErrorMessage(){		
	}
	
	ApiErrorMessage(String msg){
		this.msg = msg;
	}	
	
	@Override
    public String toString() {
      return args == null ? msg : String.format(PARAM_FORMAT, msg, Arrays.toString(args));
    }
	
	public ApiErrorMessage setArgs(Object... args) {
		this.args = args;	
		return this;
	}	
}
