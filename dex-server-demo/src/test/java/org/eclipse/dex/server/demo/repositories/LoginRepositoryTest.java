package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(LoginRepositoryTest.class);
	
	private static LoginRepository repository;
	
	private static TestContainerUtil testContainerUtil;
	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {		
			repository = RepositoryInterceptor.generateRepository(LoginRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
		      
			repository = RepositoryInterceptor.generateRepository(LoginRepository.class, testContainerUtil.getSessionFactory());         
		}
	}

	@AfterClass
	public static void tearDownAfterClass() throws Exception {
		if(!AllRepositoryTest.INTEGRATED_MODE) {
			testContainerUtil.close();
		}
	}

	@Before
	public void setUp() throws Exception {
	}

	@After
	public void tearDown() throws Exception {
	}

	@Test
	public void testFindOneById() {
		User result = repository.findOneById("hyper-admin");
		
		assertNotNull(result);
		assertEquals("hyper-admin", result.getId());
	}
}
