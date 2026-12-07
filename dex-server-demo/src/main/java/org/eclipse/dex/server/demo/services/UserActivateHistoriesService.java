package org.eclipse.dex.server.demo.services;

import static java.util.Objects.nonNull;

import java.util.Date;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.db.models.UserActivateHistories;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.UserActivateHistoriesRepository;
import org.eclipse.dex.server.demo.utils.NetWorkUtils;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;

import ua_parser.Client;
import ua_parser.Parser;

public class UserActivateHistoriesService {

	private UserActivateHistoriesRepository historyRepository;

	public UserActivateHistoriesService() {
		historyRepository = RepositoryInterceptor.generateRepository(UserActivateHistoriesRepository.class);
	}

	// 사용자 접속이력

	public ResultDataTable findHistoryAll(SearchParam searchParam) {
		// TODO Auto-generated method stub
		return historyRepository.findAll(searchParam);
	}

	public UserActivateHistories insertHistory(User user, HttpServletRequest req) {

		if (user == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		UserActivateHistories history = new UserActivateHistories();

		String userAgents = req.getHeader("user-agent");

		Parser parser;

		parser = new Parser();

		Client client = parser.parse(userAgents);

		String clientIp = NetWorkUtils.getClientIp(req);
		
		String osVersion = client.os.major + (nonNull(client.os.minor) ? "."+client.os.minor:"");
		
		String browserVersion = client.userAgent.major + (nonNull(client.userAgent.minor) ? "."+client.userAgent.minor:"");

		history.setUserId(user.getId());
		history.setUserName(user.getName());
		// history.setUserExtra(); 추가 입력 용도
		history.setOs(client.os.family.toLowerCase());
		history.setOsVersion(osVersion);
		history.setBrowserVersion(browserVersion);
		history.setBrowser(client.userAgent.family.toLowerCase());
		history.setInserted(new Date());
		history.setIp(clientIp);

		return historyRepository.insert(history);
	}
}
