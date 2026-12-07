package org.eclipse.dex.server.demo.interceptors;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.modeshape.common.text.Inflector;

public interface DefaultQuery<T> {
	
	public final Inflector inflector  = new Inflector();
	
	public ResultDataTable findAll(SearchParam param);
	public T insert(T insert);
	public T update(T update);
	public T update(T update, Session session);
	public void delete(T delete);
	
	List<T> findMatched(String column, String[] parameters);
	
	
	public default Map<Object, List<T>> findAllByColumnAndParameters(String column, String[] parameters) {					

		Class<?> target = null;
		
		Class<?>[] directInterfaces = this.getClass().getInterfaces();
		
		FindTargetEntity:
		for (Class<?> direct : directInterfaces) {
			for (Type t : direct.getGenericInterfaces()) {
				if (t instanceof ParameterizedType && t.getTypeName().contains("DefaultQuery")) {
					target = (Class<?>) ((ParameterizedType) t).getActualTypeArguments()[0];
					break FindTargetEntity;
				}
			}
		}	
		
		column = inflector.singularize(column);
		
		Method method;
		try {
			method = target.getDeclaredMethod("get" + column.substring(0, 1).toUpperCase() + column.substring(1));
		} catch (NoSuchMethodException | SecurityException e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		} 
		
		method.setAccessible(true);	
	
		List<T> mastchedList = findMatched(column, parameters);		
	
		Map<Object, List<T>> objectByCondition = mastchedList.stream().collect(Collectors.groupingBy(x -> {
			Object rtn = null;			
			try {
				return method.invoke(x);
			} catch (Exception e) {				
				System.out.println("Match error : " +  e.getMessage());
			}
			return rtn; 
		}));		
		
		
		return objectByCondition;	
	}
}
