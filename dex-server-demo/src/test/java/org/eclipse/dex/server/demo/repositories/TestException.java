package org.eclipse.dex.server.demo.repositories;

public class TestException extends Exception {
	public static String KEY_NOT_MATCH = "The result key does not match the search parameters.";
	
	public TestException(String message) {
		super(message);
	}
}