package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.RefreshDB;
import org.eclipse.dex.server.demo.utils.SqlUtil;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.rules.ExternalResource;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.containers.PostgreSQLContainer;

//@Ignore
@RunWith(Suite.class)
@SuiteClasses({ CommonRepositoryTest.class, DeviceRepositoryTest.class, 
	HierarchyGroupRepositoryTest.class, HierarchyTitleRepositoryTest.class, HierarchyItemRepositoryTest.class,
	LoginRepositoryTest.class, SecurityRepositoryTest.class, ObservationInfoRepositoryTest.class,
	ObjectAuthRepositoryTest.class, ObjectRepositoryTest.class, ResourceAuthRepositoryTest.class, ResourceRepositoryTest.class,
	UserRepositoryTest.class, UserLevelRepositoryTest.class, UserPermissionRepositoryTest.class,
	IntegratedFileRepositoryTest.class, FirmwareRepositoryTest.class, TemporaryFileRepositoryTest.class})
public class AllRepositoryTest {

	/*
	 * Logger 인스턴스가 하나라도 생성되기 전에 System.setProperty("logback.configurationFile",
	 * "logback-config.xml"); 적용해야 해당 내용이 적용됨
	 */
	private static Logger LOG;

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");
		LOG = LoggerFactory.getLogger(CommonRepositoryTest.class);
	}	
	
	public static final boolean INTEGRATED_MODE = true;
	
	public static final String POSTGRESQL_VERSION = "postgres:11.1";
	public static final String POSTGRESQL_DB_NAME = "dex-iot";
	public static final String POSTGRESQL_USER_NAME = "testcontainer";
	public static final String POSTGRESQL_USER_PASSWORD = "testcontainer";

	
	public static PostgreSQLContainer postgreSQLContainer;

	@BeforeClass
	public static void globalBeforeClass() {
		if(INTEGRATED_MODE) {					
			postgreSQLContainer = new PostgreSQLContainer(POSTGRESQL_VERSION)
				      .withDatabaseName(POSTGRESQL_DB_NAME)
				      .withUsername(POSTGRESQL_USER_NAME)
				      .withPassword(POSTGRESQL_USER_PASSWORD);
			
			LOG.info("[Global Setting] Postgresql Container Start.");
			postgreSQLContainer.start();
			
			HibernateUtil.dbKind = "postgresql";
			HibernateUtil.dbId = postgreSQLContainer.getUsername();
			HibernateUtil.dbPwd = postgreSQLContainer.getPassword();
			HibernateUtil.dbPath = postgreSQLContainer.getJdbcUrl().split("//")[1];	
			// DB Connection
	        RefreshDB refreshDB = new RefreshDB();
	        refreshDB.tryConnect();
	        
	        AppConfig.loadConfig("app.properties");
	        
	        SqlUtil.SqlFileExecute("./DB/test_import.sql");   
		}else {		
			LOG.info("Each Test use Independent Container");
		}	
	}

	@AfterClass
	public static void globalAfterClass() {
		if(INTEGRATED_MODE) {	
			LOG.info("[Global Setting] Postgresql Container Close.");
			postgreSQLContainer.close();
		}	
	}

	@ClassRule
	public static ExternalResource testRule = new ExternalResource() {
		
		@Override
		public void before() throws Throwable {				
			
			
		};

		@Override
		public void after() {
			
		};
	};

}
