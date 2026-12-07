package org.eclipse.dex.server.demo.interceptors;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import javax.ws.rs.NameBinding;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.enums.RequestSearchTarget;

// LoginInfo Work..

@NameBinding
@Inherited
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface CustomWhereClause { 
	String src();
	String target();
	String compareType();	
}