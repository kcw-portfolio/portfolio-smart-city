package org.eclipse.dex.server.demo.utils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang.StringUtils;
import org.eclipse.dex.server.demo.db.models.ObjectPermission;
import org.eclipse.dex.server.demo.db.models.ResourcePermission;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.services.ObjectAuthService;
import org.eclipse.dex.server.demo.services.ResourceAuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LwM2MAuthHelper {	
	
	private ResourceAuthService resourceAuthService = new ResourceAuthService();
	private ObjectAuthService objectAuthService = new ObjectAuthService();	
	
	private static final String COMMAND_PARAM = "command";	
	private static final String CANCEL_PARAMETER_VALUE = "cancelParameter";
	
    private static final Logger LOG = LoggerFactory.getLogger(LwM2MAuthHelper.class);
	
	enum AccessType {
		READ,
		WRITE,
		CREATE,
		DELETE,
		OBSERVE,
		EXECUTE,
		DISCOVER,
		CANCEL_TYPE1,
		CANCEL_TYPE2,
		ERROR,
		API
	}
	
	public boolean isAllowedAccess(HttpServletRequest req) {	
		HttpSession httpSession = req.getSession(false);
		boolean pass = false;
		
		try {
			
			if(req.getMethod().equals("OPTIONS")) {
				pass = true;
			}else if(httpSession != null && httpSession.getAttribute("LOGIN") != null) {
				User loginData = (User) httpSession.getAttribute("LOGIN");
				
				AccessType accessType = getAccessTypeFromRequest(req);
				String target = null;
				ObjectPermission targetObjectPermissions = null;
				ResourcePermission targetResourcePermissions = null;
				List<String> checkValues = null;
				
				if(accessType == AccessType.API) {
					pass = true;
				}else if(accessType != AccessType.ERROR) {
					target = getTargetFromRequest(req);
					checkValues = getCheckValues(target);
					
					if(checkValues != null && checkValues.size() != 0) {				
						targetObjectPermissions = objectAuthService.findOneByObjectAuthID(Integer.parseInt(checkValues.get(0)));
						
						if(targetObjectPermissions == null || getOperationPermission(targetObjectPermissions, accessTypeToString(accessType)) == null
								|| loginData.getLevel().getId() >= getOperationPermission(targetObjectPermissions, accessTypeToString(accessType))){
							pass = true;
						}
						
						if(pass && checkValues.size() == 2) {
							targetResourcePermissions = resourceAuthService.findOneByfindOneByObjectAuthIDNResourceAuthID(Integer.parseInt(checkValues.get(0))
									, Integer.parseInt(checkValues.get(1)));
							
							if(targetResourcePermissions != null && getOperationPermission(targetResourcePermissions, accessTypeToString(accessType)) != null 
									&& loginData.getLevel().getId() < getOperationPermission(targetResourcePermissions, accessTypeToString(accessType))) {
								pass = false;
							}
						}						
					}							
				}
			}			
		}catch(Exception e) {					
			e.printStackTrace();
			pass = false;
		}		
		return pass;
	}
	
	private List<String> getCheckValues(String target) {
		String[] splited = target.split("/");
		List<String> checkValues = new ArrayList<String>();
		
		if(splited.length == 0) {
			checkValues = null;
		}else if(splited.length < 3) {
			checkValues.add(splited[0]);
		}else {
			checkValues.add(splited[0]);
			checkValues.add(splited[2]);
		}			
		
		LOG.info("CheckValues : {}", Arrays.toString(checkValues.toArray()));
		return checkValues;
	}
	
	private AccessType getAccessTypeFromRequest(HttpServletRequest req) {
		String httpMethod = req.getMethod();
		String pathInfo = req.getPathInfo();
		String[] path  = pathInfo != null ? StringUtils.split(pathInfo, '/') : null;
		AccessType Type = null;
		
		switch(httpMethod) {
		case "GET":			
			if(pathInfo == null) {
				Type = AccessType.API;				
			}else if(path.length < 1) {
				Type = AccessType.ERROR;				
			}else if(path.length == 1) {
				Type = AccessType.API;
			}else if(path.length >= 2 && "discover".equals(path[path.length - 1])) {
				Type = AccessType.DISCOVER;		
			}else if(req.getParameter(COMMAND_PARAM) != null && CANCEL_PARAMETER_VALUE.equals(req.getParameter(COMMAND_PARAM))) {
				Type = AccessType.CANCEL_TYPE1;
			}else {
				Type = AccessType.READ;
			}			
			break;
		case "PUT":
			if (path.length < 3) {
				Type = AccessType.ERROR;
			}else {
				Type = AccessType.WRITE;
			}
			break;
		case "POST":
			if (path.length >= 3 && "observe".equals(path[path.length - 1])) {
				Type = AccessType.OBSERVE;
			}else if(path.length == 4){
				Type = AccessType.EXECUTE;
			}else if(2 <= path.length && path.length <= 3) {
				Type = AccessType.CREATE;
			}			
			break;
		case "DELETE":
			if(path.length >= 3 && "observe".equals(path[path.length - 1])) {
				Type = AccessType.CANCEL_TYPE2;
			}else {
				Type = AccessType.DELETE;
			}			
			break;
		default:			
			Type = AccessType.ERROR;
		}			
			
		return Type;
	}
	
	private String getTargetFromRequest(HttpServletRequest req) {
		AccessType operationType = getAccessTypeFromRequest(req);
		String clientEndpoint = getEndpointFromRequest(req);
		String target = null;
		
		switch(operationType) {
		case DISCOVER:			
			target = StringUtils.substringBetween(req.getPathInfo(), clientEndpoint, "/discover");
			break;
		case READ:
			target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
			break;
		case WRITE:
			target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);			
			break;
		case OBSERVE:
			target = StringUtils.substringBetween(req.getPathInfo(), clientEndpoint, "/observe");				
			break;
		case CREATE:
		case EXECUTE:
			target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
			break;
		case DELETE:
			target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
			break;
		case CANCEL_TYPE1:
			target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);		
			break;	
		case CANCEL_TYPE2:			
			target = StringUtils.substringsBetween(req.getPathInfo(), clientEndpoint, "/observe")[0];
			break;
		default:			
			target = null;
		}			
		
		if (target.startsWith("/")) {
			target = target.substring(1);
		}
		
		LOG.info("Target : {}", target);				
			
		return target;
	}
	
	private String getEndpointFromRequest(HttpServletRequest req) {
		String[] path = StringUtils.split(req.getPathInfo(), '/');
		String clientEndpoint = path[0];	
			
		return clientEndpoint;
	}
	
	private String accessTypeToString(AccessType type){
		String result = null;
		
		switch(type) {
			case READ:
				result = "Read";
				break;
			case WRITE:
				result = "Write";
				break;
			case CREATE:
				result = "Create";
				break;
			case DELETE:
				result = "Delete";
				break;
			case OBSERVE:
				result = "Observe";
				break;
			case EXECUTE:
				result = "Execute";
				break;
			case DISCOVER:
				result = "Discover";
				break;
			case CANCEL_TYPE1:
				result = "Observe";
				break;
			case CANCEL_TYPE2:
				result = "Observe";
				break;
			default:
				break;			
		}		
		
		LOG.info("Operator : {}", result);
		
		return result;
	}
	
	private Integer getOperationPermission(Object permissions, String operation) {		
		Integer permission = null;
		
		Class raw = permissions.getClass();
		Method method;
		
		try {
			method = raw.getDeclaredMethod("get" + operation);
			method.setAccessible(true);
			
			permission = (Integer)method.invoke(permissions);
		} catch (NoSuchMethodException | SecurityException e1) {			
			e1.printStackTrace();
		} catch (IllegalAccessException e) {			
			e.printStackTrace();
		} catch (IllegalArgumentException e) {		
			e.printStackTrace();
		} catch (InvocationTargetException e) {			
			e.printStackTrace();
		}	
		
		LOG.info("DB Permission : {}", permission);
		return permission;
	}
}
