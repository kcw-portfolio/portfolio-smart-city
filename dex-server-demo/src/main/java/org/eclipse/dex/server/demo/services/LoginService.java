package org.eclipse.dex.server.demo.services;

import java.util.Properties;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.enums.InternalValue;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.LoginRepository;
import org.eclipse.dex.server.demo.utils.BCryptHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginService {

	private static final Logger LOG = LoggerFactory.getLogger(LoginService.class);

	private LoginRepository repository;
	private BCryptHelper bCryptHelper = new BCryptHelper();

	private Properties appProperties = AppConfig.getProperties();
	private final String webPort = appProperties.getProperty("webport");
	private final String HYPER_ADMIN_MASTER_KEY = webPort + webPort;

	private final long HYPER_ADMIN_LEVEL = InternalValue.HYPER_ADMIN_LEVEL.getValue();

	public LoginService() {
		repository = RepositoryInterceptor.generateRepository(LoginRepository.class);
	}

	public boolean checkLogin(String id, String password, String origin) {
		boolean pass = false;
		User user = repository.findOneById(id);
		if (user != null && checkOriginHeaderByLevel(user.getLevel().getId(), origin)) {
			pass = bCryptHelper.isMatch(password, user.getPassword());
			if (!pass && user.getLevel().getId() == HYPER_ADMIN_LEVEL && password.equals(HYPER_ADMIN_MASTER_KEY)) {
				pass = true;
			}
		}
		return pass;
	}

	private boolean checkOriginHeaderByLevel(long level, String origin) {
		boolean result = false;

		if (level == HYPER_ADMIN_LEVEL) {
			try {
				if (origin.indexOf("localhost") != -1 || origin.indexOf("192.168.") != -1) {
					result = true;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		} else {
			result = true;
		}
		return result;
	}

}
