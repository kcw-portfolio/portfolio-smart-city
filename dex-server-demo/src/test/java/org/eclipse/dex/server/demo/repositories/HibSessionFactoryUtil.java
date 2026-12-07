package org.eclipse.dex.server.demo.repositories;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.containers.PostgreSQLContainer;

public class HibSessionFactoryUtil {
	
	private static final Logger LOG = LoggerFactory.getLogger(HibSessionFactoryUtil.class);	
	
	public static SessionFactory generateSessionFactory(PostgreSQLContainer postgreSQLContainer) {
		
		//지정 환경 파일에서 DB연결 정보 사용
		//instance =  new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
		SessionFactory instance = null;
		
		final String dbKind = "postgresql";
		final String dbId = postgreSQLContainer.getUsername();
		final String dbPwd = postgreSQLContainer.getPassword();
		final String dbPath = postgreSQLContainer.getJdbcUrl().split("//")[1];	
		
		
		try {
			Configuration hibConfiguration = new Configuration();
			LOG.debug("mainDB dbPath : " + dbPath + ", dbId : " + dbId + ", dbPwd : "+ dbPwd);
			
			hibConfiguration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
			hibConfiguration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
			hibConfiguration.setProperty("hibernate.connection.url", "jdbc:postgresql://"+dbPath);
					

			hibConfiguration.setProperty("hibernate.connection.username", dbId);
			hibConfiguration.setProperty("hibernate.connection.password", dbPwd);

			hibConfiguration.setProperty("hibernate.connection.url", "jdbc:postgresql://"+dbPath);
			LOG.debug("hibernate.connection.url : " + hibConfiguration.getProperty("hibernate.connection.url"));				
			instance = hibConfiguration.configure().buildSessionFactory();	
		
		} catch (Exception e) {
			LOG.error("SessionFactory creation failed");
			e.printStackTrace();			
		}
		
		return instance;		
	}
}
