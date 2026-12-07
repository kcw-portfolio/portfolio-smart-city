package org.eclipse.dex.server.demo.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import javax.ws.rs.NameBinding;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.enums.RequestSearchTarget;

@NameBinding
@Inherited
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface Permission { 
	String value();	
	boolean allow_self() default false;
	String session_field() default "seq";
	String search_key() default "seq";
	RequestSearchTarget search_area() default RequestSearchTarget.PATH_PARAMETER;
	/* convert_type : This option only applies when search_area = RequestSearchTarget.REQUEST_BODY */
	Class<?> convert_type() default User.class; 
	boolean need_passwd_check() default false;
}