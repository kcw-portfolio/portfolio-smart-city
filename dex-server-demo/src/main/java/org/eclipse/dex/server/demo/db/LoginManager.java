package org.eclipse.dex.server.demo.db;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.eclipse.dex.server.demo.utils.Login;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.GsonBuilder;

public class LoginManager {
	
	private static final Logger LOG = LoggerFactory.getLogger(LoginManager.class);
	
	private Login loginData = null;
	private String token = null;

	public LoginManager() {}
	
	public LoginManager(HttpServletRequest req, HttpServletResponse resp) {	
		
		String authorization = req.getHeader("Authorization");
		
		if(authorization != null && authorization.startsWith("Bearer ")){
			token = authorization.replaceFirst("Bearer ", "");
			
			decodeToken();
		}
		
		LOG.debug("logindata = " + new GsonBuilder().setPrettyPrinting().create().toJson(loginData));
	}
	
	public LoginManager(String token) {

		this.token = token;
		
		decodeToken();
	}
	
	private void decodeToken(){
		
		if(token == null) {        
			return;
		}	
	}

	public static final Integer LEVEL_SYSTEM_ADMIN = 99;//System Admin
	public static final Integer LEVEL_ORGANIZATION_MANAGER = 81;//조직관리자
	public static final Integer LEVEL_PRODUCT_MANAGER = 51;//제품관리자
	public static final Integer LEVEL_DEVICE_OWNER = 31;//기기담당자	
	
	
	//Login 관련 수정
	public boolean isLogin () {
		return loginData != null && loginData.getId() != null;
	}

	public boolean isAccessLevel (int accessLevel) {
		return isLogin() && loginData.level != null && loginData.level >= accessLevel;
	}

	public Login getLoginData() {
		return loginData;
	}	
	
	public String getToken() {
		return token;
	}
	
}
