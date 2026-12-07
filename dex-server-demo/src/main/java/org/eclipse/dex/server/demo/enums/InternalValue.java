package org.eclipse.dex.server.demo.enums;

public enum InternalValue {
	USER_LEVEL(1l),
	ADMINISTRATOR_LEVEL(900L),
	FREE_PASS_LEVEL(980L),
	HYPER_ADMIN_LEVEL(990L);
	
	private long value;
	
	InternalValue(long value){
		this.value = value;
	}
	
	public long getValue() {
		return value;
	}	
}
