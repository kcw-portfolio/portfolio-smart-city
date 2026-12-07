package org.eclipse.dex.server.demo.filters;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.UriInfo;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.enums.InternalValue;
import org.eclipse.dex.server.demo.utils.BCryptHelper;
import org.eclipse.dex.server.demo.utils.LwM2MAuthHelper;
import org.glassfish.jersey.server.ContainerRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.internal.Primitives;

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

public class ApiAuthService {
	private static final Logger LOG = LoggerFactory.getLogger(ApiAuthService.class);

	private long FREE_PASS_LEVEL_ID_THRESHOLD = InternalValue.FREE_PASS_LEVEL.getValue();

	private LwM2MAuthHelper lwm2mAuthHelper = new LwM2MAuthHelper();

	boolean authentication(ContainerRequestContext requestContext, HttpServletRequest request, ResourceInfo resourceInfo) {
		boolean result = false;
		Permission annotation = resourceInfo.getResourceMethod().getDeclaredAnnotation(Permission.class);

		if (annotation != null) {
			User user = getUserInfoFromSession(request);
			if (user != null) {
				if (verifyFreePassUser(user, FREE_PASS_LEVEL_ID_THRESHOLD) || verifyUserPermission(annotation, user) || isSelfAccess(requestContext, request, user, resourceInfo)/* || lwm2mAuthHelper.isAllowedAccess(request)*/) {
					result = true;
				}
			}
		} else {
			result = true;
		}
		return result;
	}

	User getUserInfoFromSession(HttpServletRequest request) {
		User loginData = null;
		HttpSession session = request.getSession(false);

		if (session != null) {
			loginData = (User) session.getAttribute("LOGIN");
		}
		return loginData;
	}

	boolean verifyFreePassUser(User user, long freePassLevelId) {
		return user.getLevel().getId() >= freePassLevelId;
	}

	boolean isSelfAccess(ContainerRequestContext requestContext, HttpServletRequest request, User user, ResourceInfo resourceInfo) {

		Permission annotation = resourceInfo.getResourceMethod().getDeclaredAnnotation(Permission.class);
		boolean result = false;
		UriInfo uriInfo = requestContext.getUriInfo();

		String session_target, request_search_key;
		Object value1, value2;

		boolean need_passwd_check = annotation.need_passwd_check();
		Map<String, String> passwd_msg = null;

		try {
			if (annotation.allow_self()) {

				session_target = annotation.session_field();
				request_search_key = annotation.search_key();

				value1 = strToNestedFieldValue(user, session_target);

				switch (annotation.search_area()) {
				case QUERY_STRING:
					value2 = uriInfo.getQueryParameters().getFirst(request_search_key);
					break;
				case PATH_PARAMETER:
					value2 = uriInfo.getPathParameters().getFirst(request_search_key);
					break;
				case REQUEST_BODY:
					((ContainerRequest) requestContext).bufferEntity();
					value2 = strToNestedFieldValue(((ContainerRequest) requestContext).readEntity(annotation.convert_type()), request_search_key);
					break;
				default:
					throw new Exception("Not Support yet.");
				}

				if (Primitives.isPrimitive(value1.getClass()) || Primitives.isWrapperType(value1.getClass()) || value1.getClass() == String.class) {
					result = String.valueOf(value1).equals(String.valueOf(value2));
				} else {
					throw new Exception("Session field type must be primitive or Wrapper or String type. [ " + value1.getClass() + " ]");
				}

				if (result && need_passwd_check) {

					((ContainerRequest) requestContext).bufferEntity();
					passwd_msg = ((ContainerRequest) requestContext).readEntity(Map.class);

					if (!loginPasswdCheck(user, passwd_msg)) {
						throw new Exception("Password not incorrect");
					}
				}

			}
		} catch (Exception e) {
			result = false;
			LOG.error(e.getMessage());
		}

		return result;
	}

	boolean isPermit(User user, String permissionString) {
		String[] apiPermission = permissionString.split("/");

		if (user.getLevel().getRights() != null) {
			String[] userPermissions = Stream.of(user.getLevel().getRights().split(",")).map(String::trim).toArray(String[]::new);

			List<String> splitApiPermission = new ArrayList<String>();

			for (int i = 0; i < apiPermission.length; i++) {
				splitApiPermission.add(String.join("/", Arrays.copyOfRange(apiPermission, 0, i + 1)));
			}

			for (String permission : userPermissions) {
				for (String eachPermission : splitApiPermission) {
					if (permission.equals(eachPermission)) {
						return true;
					}
				}
			}
		}

		return false;
	}

	//	boolean verifyUserPermission(Permission permissionAnotation, User user) {		
	//		boolean isValid = false;		
	//		
	//		String[] apiPermission = permissionAnotation.value().split("/");		
	//		
	//		if(user.getLevel().getRights() != null) {
	//			String[] userPermissions = Stream.of(user.getLevel().getRights().split(",")).map(String::trim).toArray(String[]::new);
	//			
	//			List<String> splitApiPermission = new ArrayList<String>();		
	//			
	//			for(int i=0; i< apiPermission.length; i++) {
	//				splitApiPermission.add(String.join("/",  Arrays.copyOfRange(apiPermission, 0, i+1)));
	//			}
	//			
	//			LOG.debug("Api Permission : {}", Arrays.toString(splitApiPermission.toArray()));
	//			
	//			PermissionLoop:
	//			for(String permission :userPermissions) {
	//				for(String eachPermission : splitApiPermission) {
	//					if(permission.equals(eachPermission)) {
	//						isValid = true;
	//						break PermissionLoop;
	//					}
	//				}			
	//			}			
	//		}	
	//		
	//		LOG.debug("verifyUserPermission : {}", isValid);									
	//		return isValid;
	//	}
	//
	boolean verifyUserPermission(Permission permissionAnotation, User user) {
		boolean isValid = false;
		String[] totalPermission = permissionAnotation.value().trim().split(",");

		for (String str : totalPermission) {
			String[] apiPermission = str.split("/");

			if (user.getLevel().getRights() != null) {
				String[] userPermissions = Stream.of(user.getLevel().getRights().split(",")).map(String::trim).toArray(String[]::new);

				List<String> splitApiPermission = new ArrayList<String>();

				for (int i = 0; i < apiPermission.length; i++) {
					splitApiPermission.add(String.join("/", Arrays.copyOfRange(apiPermission, 0, i + 1)));
				}

				LOG.debug("Api Permission : {}", Arrays.toString(splitApiPermission.toArray()));

				PermissionLoop: for (String permission : userPermissions) {
					for (String eachPermission : splitApiPermission) {
						if (permission.equals(eachPermission)) {
							isValid = true;
							break PermissionLoop;
						}
					}
				}
			}

			if (user.getPermission() != null) {
				String[] userPermissions = Stream.of(user.getPermission().split(",")).map(String::trim).toArray(String[]::new);

				List<String> splitApiPermission = new ArrayList<String>();

				for (int i = 0; i < apiPermission.length; i++) {
					splitApiPermission.add(String.join("/", Arrays.copyOfRange(apiPermission, 0, i + 1)));
				}

				LOG.debug("Api Permission : {}", Arrays.toString(splitApiPermission.toArray()));

				PermissionLoop: 
					for (String permission : userPermissions) {
					for (String eachPermission : splitApiPermission) {
						if (permission.equals(eachPermission)) {
							isValid = true;
							break PermissionLoop;
						}
					}
				}
			}

		}

		LOG.debug("verifyUserPermission : {}", isValid);
		return isValid;
	}
	//

	Object strToNestedFieldValue(Object obj, String fieldName) {
		Object result = null;
		Field srcField = null;
		Object before_instance = obj;
		String[] nestedField = null;
		Field[] resourceFields = null;

		try {
			nestedField = fieldName.split("\\.");

			if (nestedField.length == 0) {
				nestedField = new String[] { fieldName };
			}

			resourceFields = obj.getClass().getDeclaredFields();

			for (String splitedField : nestedField) {
				for (Field f : resourceFields) {
					if (f.getName().equals(splitedField)) {
						srcField = f;
						srcField.setAccessible(true);

						resourceFields = srcField.get(before_instance).getClass().getDeclaredFields();
						before_instance = srcField.get(before_instance);

						break;
					}
				}
			}

			if (srcField != null) {
				result = before_instance;
			}

		} catch (Exception e) {
			LOG.error(e.getMessage());
		}

		return result;
	}

	boolean loginPasswdCheck(User loginUser, Map<String, String> passwd_msg) {
		boolean result = false;

		if (loginUser != null) {
			BCryptHelper bCryptHelper = new BCryptHelper();

			if (bCryptHelper.isMatch(passwd_msg.get("password"), loginUser.getPassword())) {
				result = true;
			}
		}

		return result;
	}
}
