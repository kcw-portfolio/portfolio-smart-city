package org.eclipse.dex.server.demo.utils;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HibernateUtil {

	private static final Logger LOG = LoggerFactory.getLogger(HibernateUtil.class);
	private static StandardServiceRegistry registry;
	private static SessionFactory instance = null;

	public static String dbId;
	public static String dbPwd;
	public static String dbPath;
	public static String dbKind;
	
	public static SessionFactory getInstance() {
	   
		if(instance == null) {
    	  
			//지정 환경 파일에서 DB연결 정보 사용
			//instance =  new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
			
			try {
				Configuration hibConfiguration = new Configuration();
				LOG.debug("mainDB dbKind : " +  dbKind + ", dbPath : " + dbPath + ", dbId : " + dbId + ", dbPwd : "+ dbPwd);
				
				if("mysql".equals(dbKind.toLowerCase())) {					
					hibConfiguration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
//					hibConfiguration.setProperty("hibernate.hikari.dataSourceClassName", "com.mysql.jdbc.jdbc2.optional.MysqlDataSource");	
					hibConfiguration.setProperty("hibernate.hikari.dataSourceClassName", "com.mysql.cj.jdbc.MysqlDataSource");						
					hibConfiguration.setProperty("hibernate.hikari.dataSource.url", "jdbc:mysql://"+dbPath);
				} else {			
                    hibConfiguration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");				
					hibConfiguration.setProperty("hibernate.hikari.dataSourceClassName", "org.postgresql.ds.PGSimpleDataSource");
					hibConfiguration.setProperty("hibernate.hikari.dataSource.url", "jdbc:postgresql://"+dbPath);
				}		
				
				hibConfiguration.setProperty("hibernate.connection.provider_class", "org.hibernate.hikaricp.internal.HikariCPConnectionProvider");					
				hibConfiguration.setProperty("hibernate.hikari.minimumIdle", "12");
				hibConfiguration.setProperty("hibernate.hikari.maximumPoolSize", "30");
				hibConfiguration.setProperty("hibernate.hikari.idleTimeout", "30000");								

				hibConfiguration.setProperty("hibernate.hikari.dataSource.user", dbId);
				hibConfiguration.setProperty("hibernate.hikari.dataSource.password", dbPwd);		
			
				LOG.debug("hibernate.connection.url : " + hibConfiguration.getProperty("hibernate.connection.url"));	
				
				instance = hibConfiguration.configure().buildSessionFactory();
			
			} catch (Exception e) {
				LOG.error("SessionFactory creation failed");
				e.printStackTrace();
				if (registry != null) {
					StandardServiceRegistryBuilder.destroy(registry);
				}
			}
		 
		}
		return instance;
	}

    public static Session getSession(){
    	return HibernateUtil.getInstance().openSession();
    }
}
