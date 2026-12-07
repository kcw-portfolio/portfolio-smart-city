package org.eclipse.dex.server.demo.interceptors;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.annotations.Validate;
import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.HierarchyTitle;
import org.eclipse.dex.server.demo.enums.ValidationType;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.HierarchyGroupService;
import org.eclipse.dex.server.demo.services.HierarchyItemService;
import org.eclipse.dex.server.demo.services.HierarchyTitleService;

import net.bytebuddy.ByteBuddy;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.implementation.SuperMethodCall;
import net.bytebuddy.implementation.bind.annotation.AllArguments;
import net.bytebuddy.implementation.bind.annotation.Origin;
import net.bytebuddy.implementation.bind.annotation.This;
import net.bytebuddy.matcher.ElementMatchers;


public class ServiceInterceptor {
	
	public static void onMethodEnter(@Origin Method method, @AllArguments Object[] args, @This Object obj) throws GwanakException {
		
		Parameter[] parameters = method.getParameters();		
		
		for(int i = 0 ; i< parameters.length ; i++) {
			Validate ann = parameters[i].getDeclaredAnnotation(Validate.class);
			
			if(ann != null) {
				if(!validateByType(ann.crudType(), args[i])) {
					throw new GwanakException(Status.BAD_REQUEST, "Bad request.");
				}				
			}				
		}		
	}
	
	private static boolean validateByType(ValidationType type, Object args) throws GwanakException{
		boolean result = true;
		
		switch(type) {
		case DELETE:
		case READ:
			readValidation(args);
			break;
		case CREATE:
			createValidation(args);
			break;
		case UPDATE:
			updateValidation(args);
			break;	
		case DUPLICATE_CHECK:
			duplicateValidation(args);
			break;
		default:
			
		}
		
		return result;
	}
	
	private static boolean duplicateValidation(Object args) throws GwanakException {
		boolean result = true;	
		
		if(args == null) {
			throw new GwanakException(Status.BAD_REQUEST, "Invalid parameter.");
		}
		
		if(args instanceof HierarchyGroup) {
			
			
		}else if(args instanceof HierarchyTitle) {
			
			HierarchyTitle title = (HierarchyTitle) args;	
			
			if(readValidation(title) != null) {
									
			}
			
		}else if(args instanceof HierarchyItem) {
			
		}else {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Not supported target.");
		}			
		
		return result;			
	}

	private static boolean updateValidation(Object args) throws GwanakException {
		boolean result = true;	
		
		if(args == null) {
			throw new GwanakException(Status.BAD_REQUEST, "Invalid parameter.");
		}
		
		if(args instanceof HierarchyGroup) {
			HierarchyGroup group = (HierarchyGroup) args;			
			HierarchyGroup old;
			
			
			
		}else if(args instanceof HierarchyTitle) {
			
			HierarchyTitle title = (HierarchyTitle) args;	
			HierarchyTitle old;
			
		
			
		}else if(args instanceof HierarchyItem) {
			HierarchyItem item = (HierarchyItem) args;
			HierarchyItem old;
			
			if((old = (HierarchyItem) readValidation(item)) != null) {				
								
			}	
		}else {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Not supported target.");
		}			
		
		return result;			
	}

	private static boolean createValidation(Object args) throws GwanakException {
		boolean result = true;	
		
		if(args == null) {
			throw new GwanakException(Status.BAD_REQUEST, "Invalid parameter.");
		}
		
		if(args instanceof HierarchyGroup) {
			
			
		}else if(args instanceof HierarchyTitle) {
			
			
			
		}else if(args instanceof HierarchyItem) {
			HierarchyItem item = (HierarchyItem) args;
			
			if(readValidation(item.getHierarchyGroup()) != null) {
				
				if(item.getName() == null) {
					throw new GwanakException(Status.BAD_REQUEST, "Name empty.");
				}					
			}	
		}else {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Not supported target.");
		}			
		
		return result;		
	}

	private static Object readValidation(Object args) throws GwanakException {	
		
		Object previous = null;	
		
		if(args == null) {
			throw new GwanakException(Status.BAD_REQUEST, "Invalid parameter.");
		}
		
		if(args instanceof HierarchyGroup) {
			HierarchyGroup group = (HierarchyGroup) args;
			String id = group.getId();
			Long seq = group.getSeq();
			
			if(id == null && seq == null) {					
				throw new GwanakException(Status.BAD_REQUEST, "Id or Seq empty.");
			}
			
			if((seq != null && (previous = HierarchyGroupService.findOneBySeq(seq)) == null)){					
				throw new GwanakException(Status.NOT_FOUND, "HierarchyGroup not exist.");				
			}
			
			if((seq == null && id != null && (previous = HierarchyGroupService.findOneById(id)) == null)){					
				throw new GwanakException(Status.NOT_FOUND, "HierarchyGroup not exist.");				
			}
					
		}else if(args instanceof HierarchyTitle) {
			
			HierarchyTitle title = (HierarchyTitle) args;			
			
			if(readValidation(title.getGroup()) != null) {
				
				if(title.getSeq() == null) {
					throw new GwanakException(Status.BAD_REQUEST, "Seq is empty.");
				}
				
				if((previous = HierarchyTitleService.findOneBySeq(title.getSeq())) == null) {
					throw new GwanakException(Status.NOT_FOUND, "HierarchyTitle not exist.");
				}			
			}		
			
		}else if(args instanceof HierarchyItem) {
			HierarchyItem item = (HierarchyItem) args;
			
			if(readValidation(item.getHierarchyGroup()) != null) {
				
				if(item.getSeq() == null) {
					throw new GwanakException(Status.BAD_REQUEST, "Seq is empty.");
				}
				
				if((previous = HierarchyItemService.findOneBySeq(item.getSeq())) == null) {
					throw new GwanakException(Status.NOT_FOUND, "HierarchyItem not exist.");
				}			
			}	
		}else {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Not supported target.");
		}			
		
		return previous;
	}
	
	public static <T> T generateService(Class<T> service) {
		T result = null;
		  
		try {			
			result = new ByteBuddy()
					  .subclass(service)
					  .method(ElementMatchers.any())
					  .intercept(MethodDelegation.to(ServiceInterceptor.class)
					        .andThen(SuperMethodCall.INSTANCE))
					  .make()
					  .load(service.getClassLoader())
					  .getLoaded()
					  .getConstructor()
					  .newInstance();	
		} catch (Exception e) {		
			e.printStackTrace();
		}
		
		return result;
	}
}
