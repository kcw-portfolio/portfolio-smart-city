package org.eclipse.dex.server.demo.services;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.RefreshDB;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Ignore;
import org.junit.rules.ExternalResource;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

@Ignore
@RunWith(Suite.class)
@SuiteClasses({ Practice1Test.class, Practice2Test.class})
public class AllTests {	
	
	/*
	 * Logger 인스턴스가 하나라도 생성되기 전에 System.setProperty("logback.configurationFile", "logback-config.xml"); 적용해야 해당 내용이 적용됨
	 */
	@BeforeClass
	public static void globalBeforeClass() {
		System.err.println("Global Before Class");
		System.setProperty("logback.configurationFile", "logback-config.xml");						

		AppConfig.loadConfig("app.properties");
		
		HibernateUtil.dbKind = AppConfig.getProperties().getProperty("databaseKind");
        HibernateUtil.dbPath = AppConfig.getProperties().getProperty("databasePath");
		HibernateUtil.dbId = AppConfig.getProperties().getProperty("databaseId");
		HibernateUtil.dbPwd = AppConfig.getProperties().getProperty("databasePassword");
		
		System.err.println("Database : Path " + HibernateUtil.dbPath + ", dbId : " + HibernateUtil.dbId + ", dbPwd : "+ HibernateUtil.dbPwd);
		
		// DB Connection
		RefreshDB refreshDB = new RefreshDB();
		refreshDB.tryConnect();		
	
	}
	
	@AfterClass
	public static void globalAfterClass() {
		System.err.println("Global After Class");
	}
	
	@ClassRule
    public static ExternalResource testRule = new ExternalResource(){
        
            protected void before() throws Throwable{
         	
            };

            @Override
            protected void after(){
               
            };
    };

}
