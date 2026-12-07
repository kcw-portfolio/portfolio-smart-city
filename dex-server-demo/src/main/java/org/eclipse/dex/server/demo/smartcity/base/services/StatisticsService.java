package org.eclipse.dex.server.demo.smartcity.base.services;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.repositories.StatisticsRepository;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.json.simple.JSONObject;

public class StatisticsService {
	
	static StatisticsRepository sRepository = RepositoryInterceptor.generateRepository(StatisticsRepository.class);

	public static JSONObject findStatistics(SearchParam searchParam, User user) {
		// TODO Auto-generated method stub
		
		return sRepository.findStatistics(searchParam, user);
	}

}
