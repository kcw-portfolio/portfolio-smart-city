package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.security.Security;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.demo.db.models.HierarchyTitle;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SecurityRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(SecurityRepositoryTest.class);
	
	private static TestContainerUtil testContainerUtil;

	private static SecurityRepository repository;
	
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {		
			repository = RepositoryInterceptor.generateRepository(SecurityRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
				      		        
			repository = RepositoryInterceptor.generateRepository(SecurityRepository.class, testContainerUtil.getSessionFactory());         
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
	public void testFindOneBySecurityId() {
		HibSecurity result = repository.findOneBySecurityId(1);
		
		assertNotNull(result);
		assertEquals(1, result.getSecurityId().intValue());
	}

	@Test
	public void testFindOneByEndpoint() {
		HibSecurity result = repository.findOneByEndpoint("x509_test");
		
		assertNotNull(result);
		assertEquals("x509_test", result.getEndpoint());
	}

	@Test
	public void testDeleteBySecurityId() {
		repository.deleteBySecurityId(2);
	}

	@Test
	public void testFindSecurityCount() {
		long result = repository.findSecurityCount(null, null, null);
		
		assertTrue(result != 0);
	}

	@Test
	public void testDeleteHibSecuritys() {
		repository.deleteHibSecuritys(new int[] {3});
	}

	@Test
	public void testFindAll() {
		ResultDataTable result = repository.findAll(null);
		
		assertNotNull(result);
		assertEquals(0, result.getTotal());		
		assertFalse(result.getData().isEmpty());
	}

	@Test
	public void testInsert() {
		HibSecurity newItem = new HibSecurity();
		newItem.setEndpoint("security_test");
		newItem.setPreSharedKey("747408".getBytes());
		newItem.setIdentity("security");
		
		HibSecurity result = repository.insert(newItem);
		
		assertNotNull(result);
		assertEquals("security_test", result.getEndpoint());		
		assertArrayEquals("747408".getBytes(), result.getPreSharedKey());
		assertEquals("security", result.getIdentity());
	}

	@Test
	public void testUpdate() throws Exception {
		HibSecurity updateItem = new HibSecurity();
		updateItem.setSecurityId(1);
		updateItem.setEndpoint("x509");
		updateItem.setUseX509Cert(false);
		
		HibSecurity result = repository.update(updateItem);
		
		assertNotNull(result);
		assertFalse(result.isUseX509Cert());
	}

	@Test
	public void testDelete() throws Exception {
		HibSecurity delete = new HibSecurity();
		delete.setSecurityId(4);
		
		repository.delete(delete);
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"x509_test"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<HibSecurity> result = repository.findMatched("endpoint", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(HibSecurity d : result) {
			if(!searchKeyList.contains(d.getEndpoint())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<HibSecurity>> find = repository.findAllByColumnAndParameters("securityId", new String[]{"1"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
