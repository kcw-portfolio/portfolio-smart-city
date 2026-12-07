package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.ApiAccessLog;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
	
public interface ApiAcessLogRepository extends DefaultQuery<ApiAccessLog>, SessionFactoryAccessable {
		
	
}
