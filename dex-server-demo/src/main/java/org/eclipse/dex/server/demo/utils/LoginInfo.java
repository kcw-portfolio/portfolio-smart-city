package org.eclipse.dex.server.demo.utils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.enums.InternalValue;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.ComparisionValueExtractionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginInfo implements ComparisionValueExtractionService {

	private static final Logger LOG = LoggerFactory.getLogger(LoginInfo.class);

	/*
	------------------------------------------------------------
	Permission Priority
	------------------------------------------------------------
		1. AREA
			- LOGGER의 AREA가 아닌 항목은 CRUD 불가
			- AREA 전체 보기(/api/areas)
			  > LOGGER의 AREA 만 반환
			  > ROOT는 AREA가 없는 경우(==1) 전체를 반환
			    (소속AREA에 대한 검사를 하지 않음)
		2. ROOT
			- 전산관리자와 최고 관리자는 권한 부여 없이 모든 권한 소유
		
		Constants:
		- LOGGER - 로그인 된 사용자
		- HYPER - LOGGER.level.id == 990
		- SUPER - LOGGER`level.id == 980
		- ROOT - HYPER | SUPER
		- ADMIN - LOGGER.level.id >= 900
		- AREA - LOGGER.area.seq
	*/
	
	private enum ROLE {
		FREEPASS, LIMITED_USER, DEV
	}
	
	private Long userSeq;
	
	private Long userDomainSeq;
	
	private Long userLevelId;
	
	private ROLE userRole;
	
	private String userRights;
	
	public static LoginInfo getLoginInfo(HttpServletRequest srcRequest) {
		LoginInfo result = null;
		
		if(!"dev".equals(AppConfig.getProperties().getProperty("devMode").toString())) {		
				
			HttpSession httpSession = srcRequest.getSession(false);
			User loginData = null;
			Object sessionLoginData;
			
			if(httpSession == null) {
				throw new GwanakException(Status.UNAUTHORIZED, "Session not found.");
			}				
			
			sessionLoginData = httpSession.getAttribute("LOGIN");
			
			if(sessionLoginData == null) {
				throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Login data notfund.");
			}			
		
			loginData = (User)sessionLoginData;				
			
			result = new LoginInfo(loginData.getLevel().getId() >= InternalValue.FREE_PASS_LEVEL.getValue() ?
					ROLE.FREEPASS : ROLE.LIMITED_USER,
					loginData.getSeq(), loginData.getLevel().getId(), loginData.getDomain().getSeq(), loginData.getLevel().getRights());				
		}
		
		return result;		
	}
	
	public LoginInfo(ROLE userRole, Long userSeq, Long userLevelId, String userRights) {
		this.userRole = userRole;
		this.userSeq = userSeq;
		this.userLevelId = userLevelId;
		this.userRights = userRights;
	}
	
	public LoginInfo(ROLE userRole, Long userSeq, Long userLevelId, Long userDomainSeq, String userRights) {
		this(userRole, userSeq, userLevelId, userRights);	
		this.userDomainSeq = userDomainSeq;
	}
	
	public LoginInfo(ROLE userRole) {
		this(userRole, null, null, null);		
	}
	
	
	public LoginInfo(HttpServletRequest srcRequest) {		
		
		try {		
			
			HttpSession httpSession = srcRequest.getSession(false);
			
			User loginData = null;
			Object sessionLoginData = httpSession.getAttribute("LOGIN");
			
			if(sessionLoginData != null) {
				loginData = (User)sessionLoginData;
				
				this.userRole = loginData.getLevel().getId() >= InternalValue.FREE_PASS_LEVEL.getValue() ?
						ROLE.FREEPASS : ROLE.LIMITED_USER;			
				
				this.userSeq = loginData.getSeq();
				this.userDomainSeq = loginData.getDomain().getSeq();
				this.userLevelId = loginData.getLevel().getId();
				this.userRights =  loginData.getLevel().getRights();		
			}else {
				this.userRole = ROLE.DEV;
			}
			
		} catch (Exception e) {
			e.printStackTrace();				
		}		
	}

	public Long getUserSeq() {
		return userSeq;
	}

	public void setUserSeq(Long userSeq) {
		this.userSeq = userSeq;
	}

	public Long getUserDomainSeq() {
		return userDomainSeq;
	}

	public void setUserDomainSeq(Long userDomainSeq) {
		this.userDomainSeq = userDomainSeq;
	}

	public Long getUserLevelId() {
		return userLevelId;
	}


	public void setUserLevelId(Long userLevelId) {
		this.userLevelId = userLevelId;
	}

	public ROLE getUserRole() {
		return userRole;
	}

	public void setUserRole(ROLE userRole) {
		this.userRole = userRole;
	}

	public String getUserRights() {
		return userRights;
	}

	public void setUserRights(String userRights) {
		this.userRights = userRights;
	}		
	
	public boolean isFreePassUser() {
		return userRole == ROLE.FREEPASS;
	}
	
	public boolean isDevUser() {
		return userRole == ROLE.DEV;
	}
	
	public boolean isLimitedUser() {
		return userRole == ROLE.LIMITED_USER;
	}

	@Override
	public Long extractByName(String name) {
		Long result = null;
		
		switch(name.toLowerCase()) {
		case "seq":
			result = userSeq;
			break;
		case "domainseq":
			result = userDomainSeq;
			break;
		case "levelid":
			result = userLevelId;
			break;
		default:
			LOG.info("Extract Impossible.");
			break;
		}
		return result;
	}
}
