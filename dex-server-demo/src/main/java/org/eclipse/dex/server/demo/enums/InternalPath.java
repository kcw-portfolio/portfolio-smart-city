package org.eclipse.dex.server.demo.enums;

public enum InternalPath {	
	
	DB_MODEL("org.eclipse.dex.server.demo.db.models"),
	ROOT_PATH("org.eclipse.dex.server.demo");
	
	final private String packagePath;
	
	InternalPath(String packagePath){
		this.packagePath = packagePath;
	}
	
	public String getPackagePath() {
		return packagePath;
	}
}

