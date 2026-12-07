package org.eclipse.dex.server.demo.interceptors;

import java.lang.reflect.Method;

import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.bytebuddy.ByteBuddy;
import net.bytebuddy.implementation.FixedValue;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.implementation.bind.annotation.AllArguments;
import net.bytebuddy.implementation.bind.annotation.Origin;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import net.bytebuddy.implementation.bind.annotation.This;
import net.bytebuddy.matcher.ElementMatchers;

public class RepositoryInterceptor {

	private static final Logger LOG = LoggerFactory.getLogger(RepositoryInterceptor.class);

	@RuntimeType
	public static Object intercept(@AllArguments Object[] allArguments, @Origin Method method, @This Object self)
			throws Exception {

		LOG.debug("Interceptor Repository [\n name = {}, \n Total Parameters = {}, \n returnType = {}]",
				method.getName(), method.getParameterCount(), method.getReturnType(), method);
		
		Object returnValue = null;

		QueryBase newQuery = new QueryBase(method, allArguments, self, (self instanceof SessionFactoryAccessable) ?
				((SessionFactoryAccessable)self).getSessionFactory() : HibernateUtil.getInstance());

		if (newQuery.executable()) {
			returnValue = newQuery.executeQuery();
		}

		return returnValue;
	}

	@RuntimeType
	public Object interceptToNonStaticMethod(@AllArguments Object[] allArguments, @Origin Method method,
			@This Object self) throws Exception {

		LOG.debug("Interceptor Repository [\n name = {}, \n Total Parameters = {}, \n returnType = {}]",
				method.getName(), method.getParameterCount(), method.getReturnType(), method);

		Object returnValue = null;

		QueryBase newQuery = new QueryBase(method, allArguments, self, null);

		if (newQuery.executable()) {
			returnValue = newQuery.executeQuery();
		}

		return returnValue;
	}

	public static <T> T generateRepository(Class<T> repository) {
		return generateRepository(repository, null);
	}

	public static <T> T generateRepository(Class<T> repository, SessionFactory sessionFactory) {
		
		T result = null;
	
		try {			
			result = new ByteBuddy().subclass(repository)
					.method(ElementMatchers.isDeclaredBy(SessionFactoryAccessable.class))
					.intercept(FixedValue.value(sessionFactory == null ? HibernateUtil.getInstance() : sessionFactory))	
					.method(ElementMatchers.not(ElementMatchers.isDefaultMethod().or(ElementMatchers.isDeclaredBy(SessionFactoryAccessable.class))))
					.intercept(MethodDelegation.withDefaultConfiguration().filter(ElementMatchers.isStatic())
							.to(RepositoryInterceptor.class))					
					.make().load(repository.getClassLoader()).getLoaded().getConstructor().newInstance();		

		} catch (Exception e) {
			e.printStackTrace();
		}

		return result;
	}
}
