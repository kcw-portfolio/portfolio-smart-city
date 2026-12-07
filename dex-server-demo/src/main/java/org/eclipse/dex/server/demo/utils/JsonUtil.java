package org.eclipse.dex.server.demo.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.hibernate5.Hibernate5Module;
import com.github.bohnman.squiggly.Squiggly;
import com.github.bohnman.squiggly.util.SquigglyUtils;

public class JsonUtil {
	 
	private static final Logger LOG = LoggerFactory.getLogger(JsonUtil.class);  
      	
  	 
    /**
     * 반환 데이터중 지정 항목만 Return 
     *
     * @param object Object : 대상 객체
     * @param filterStirng String : 반환 항목 리스트
     * @param pageing int : 페이징 사용을  위한 구분자(0:비사 용, 1:사용)
     * @return String
     */	
    public static String getFilterJsonString(Object object,String filterStirng)
    {
     
    	String jsonString = null;
		ObjectMapper mapper = null;
		String rtnMessage ="";
    	try {
    		
    		if(object instanceof ResultDataTable) {
    			if(((ResultDataTable)object).getTotal() != 0) {
    				filterStirng = "total,data["+filterStirng+"]";
    			}else {
    				object = ((ResultDataTable)object).getData();
    			}   			
    		}
    		
    		mapper = Squiggly.init(new ObjectMapper(), filterStirng);
    		
    		Hibernate5Module module = new Hibernate5Module();
       		mapper.registerModule(module);
    		
			jsonString = SquigglyUtils.stringify(mapper, object);
			
		} catch (Exception e) {
			e.printStackTrace();
			rtnMessage = "getFilterJsonString error : " + e.getMessage();
			LOG.error(rtnMessage);
		}    	
    	return jsonString;
    }
}