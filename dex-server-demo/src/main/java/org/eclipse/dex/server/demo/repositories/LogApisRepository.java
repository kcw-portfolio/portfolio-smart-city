package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.LogApis;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;

public interface LogApisRepository extends DefaultQuery<LogApis>, SessionFactoryAccessable {
	
	
}