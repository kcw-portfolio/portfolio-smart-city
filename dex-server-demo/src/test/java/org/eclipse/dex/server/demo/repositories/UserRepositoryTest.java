package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(UserRepositoryTest.class);
	
	private static TestContainerUtil testContainerUtil;

	private static UserRepository repository;	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {		
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(UserRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();		
			  		        
			repository = RepositoryInterceptor.generateRepository(UserRepository.class, testContainerUtil.getSessionFactory());         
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

	@Test
	public void testFindOneBySeqLong() {
		User result = repository.findOneBySeq(1l);
		
		assertNotNull(result);
		assertEquals(1l, result.getSeq().longValue());
	}

	@Test
	public void testFindOneByEmail() {
		User result = repository.findOneByEmail("hyper-admin@iot-based.system");
		
		assertNotNull(result);
		assertEquals("hyper-admin@iot-based.system", result.getEmail());		
	}

	@Test
	public void testFindOneByName() {
		String searchParam = "Hyper Administrator";
		
		User result = repository.findOneByName(searchParam);
		assertNotNull(result);
		assertEquals(searchParam, result.getName());
	}

	@Test
	public void testFindOneByIdAndEmail() {
		User result = repository.findOneByIdAndEmail("hyper-admin", "hyper-admin@iot-based.system");
		
		assertNotNull(result);
		assertEquals("hyper-admin", result.getId());
		assertEquals("hyper-admin@iot-based.system", result.getEmail());	
	}

	@Test
	public void testFindAllBySeqIn() {
		boolean validate = true;
		List<Long> targets = Arrays.asList(new Long[] {
			1l,2l,3l
		});
		
		// java8 +  : String[]:new , else : new String[0] or new String[size]
		List<User> result = (List<User>) repository.findAllBySeqIn(targets).getData(); 
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(User u : result) {
			if(!targets.contains(u.getSeq())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);		
	}

	@Test
	public void testDeleteBySeqIn() {
		repository.deleteBySeqIn(Arrays.asList(new Long[] {1000l, 1001l}));
	}

	@Test
	public void testCountById() {
		long result = repository.countById("hyper-admin");		
		assertEquals(1l, result);		
	}

	@Test
	public void testFindAllByIdOfHierarchyGroupOfDomainAndSeqOfDomainIn() throws TestException {
		String searchGroupId = "domains";
		List<Long> searchSeqs = Arrays.asList(new Long[] {1l, 2l});
		
		List<User> result = (List<User>) repository.findAllByIdOfHierarchyGroupOfDomainAndSeqOfDomainIn(searchGroupId, searchSeqs, null, null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(User u : result) {
			if(!searchGroupId.equals(u.getDomain().getHierarchyGroup().getId()) || !searchSeqs.contains(u.getDomain().getSeq())) {
				throw new TestException(TestException.KEY_NOT_MATCH);
			}
		}	
	}

	@Test
	public void testFindAllSearchParam() {
		List<User> result = (List<User>) repository.findAll(null).getData();		
		assertNotNull(result);
		assertFalse(result.isEmpty());
	}

	@Test
	public void testInsert() {
		User newItem = new User("newUser", "user", "user", "newPassWD",  
				"010-1111-1111", "new@iot-based.system", null);
		
		User result = repository.insert(newItem);
		
		assertNotNull(result);
		assertEquals(newItem.getId(), result.getId());
		assertEquals(newItem.getName(), result.getName());
		assertEquals(newItem.getPassword(), result.getPassword());	
	}

	@Test
	public void testUpdate() throws Exception {
		User updateItem = new User();
		updateItem.setId("hyper-admin");
		updateItem.setSeq(1l);
		updateItem.setPhone("010-2222-2222");
		updateItem.setEmail("updatedEmail@gmail.com");
		
		User result = repository.update(updateItem);		
		
		assertNotNull(result);
		assertEquals(updateItem.getSeq(), result.getSeq());
		assertEquals(updateItem.getPhone(), result.getPhone());		
	}

	@Test
	public void testDelete() throws Exception {
		User delete = new User();
		User exist = null;
		
		delete.setSeq(1002l);
		
		repository.delete(delete);
		
		exist = repository.findOneBySeq(1002l);
		
		assertEquals(null, exist);	
	}

	@Test
	public void testFindMatched() throws TestException {
		String[] searchKeys = new String[] {"hyper-admin", "super-admin"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<User> result = repository.findMatched("id", searchKeys);	
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(User d : result) {
			if(!searchKeyList.contains(String.valueOf(d.getId()))) {
				throw new TestException(TestException.KEY_NOT_MATCH);
			}
		}		
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		String[] searchParams = new String[]{"hyper-admin", "super-admin"};
		
		Map<Object, List<User>> find = repository.findAllByColumnAndParameters("id", searchParams);
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());		
	}

}
