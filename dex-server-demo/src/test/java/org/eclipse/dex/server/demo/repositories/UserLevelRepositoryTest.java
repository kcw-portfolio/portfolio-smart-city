package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserLevelRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(UserLevelRepositoryTest.class);
	
	private static TestContainerUtil testContainerUtil;

	private static UserLevelRepository repository;	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(UserLevelRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
		      		        
			repository = RepositoryInterceptor.generateRepository(UserLevelRepository.class, testContainerUtil.getSessionFactory());         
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
		UserLevel result = repository.findOneById(1l);
		
		assertNotNull(result);
		assertEquals(1l, result.getId().longValue());
	}

	@Test
	public void testFindOneByName() {
		String searchName = "Tenant";
		
		UserLevel result = repository.findOneByName(searchName);
		
		assertNotNull(result);
		assertEquals(searchName, result.getName());
	}

	@Test
	public void testFindAllByIdInListOfLong() throws TestException {
		String[] searchKeys = new String[]{"970", "980"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<UserLevel> result = repository.findMatched("id", searchKeys);	
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(UserLevel d : result) {
			if(!searchKeyList.contains(String.valueOf(d.getId()))) {
				throw new TestException(TestException.KEY_NOT_MATCH);
			}
		}
	}

	@Test
	public void testDeleteByIdIn() {
		repository.deleteByIdIn(Arrays.asList(new Long[] {980l}));
	}

	@Test
	public void testFindAll() {
		List<UserLevel> result = (List<UserLevel>) repository.findAll(null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
	}
	
	@Test
	public void testFindAllWithPaging() throws Exception {
		SearchParam param = new SearchParam();
		param.setPage("1");
		param.setLimit("2");
		
		ResultDataTable result = repository.findAll(param);
		
		assertNotNull(result);
		assertTrue(result.getTotal() != 0);
		assertFalse(result.getData().isEmpty());
	}

	@Test
	public void testInsert() {
		UserLevel newItem = new UserLevel((long) 7777, "테스트 권한", "Test", null);		
		UserLevel result = repository.insert(newItem);
		
		assertNotNull(result);
		assertEquals(newItem.getId(), result.getId());
		assertEquals(newItem.getName(), result.getName());	
	}

	@Test
	public void testUpdate() throws Exception {
		UserLevel updateItem = new UserLevel((long) 1, "업데이트 테스트", "업데이트 테스트", null);		
		updateItem.setSeq(1l);
		UserLevel result = repository.update(updateItem);
		
		assertNotNull(result);
		assertEquals(updateItem.getId(), updateItem.getId());
		assertEquals(updateItem.getName(), updateItem.getName());	
	}

	@Test
	public void testDelete() throws Exception {
	
		UserLevel delete = new UserLevel();
		UserLevel exist = null;
		
		delete.setId(10000l);
		delete.setSeq(4l);
		
		repository.delete(delete);
		
		exist = repository.findOneById(10000l);
		
		assertEquals(null, exist);	
	}

	@Test
	public void testFindMatched() throws TestException {
		String[] searchKeys = new String[]{"Hyper admin", "Super admin"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<UserLevel> result = repository.findMatched("name_en", searchKeys);	
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(UserLevel d : result) {
			if(!searchKeyList.contains(String.valueOf(d.getName_en()))) {
				throw new TestException(TestException.KEY_NOT_MATCH);
			}
		}	
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		String[] searchParams = new String[]{"Hyper admin", "Super admin"};
		
		Map<Object, List<UserLevel>> find = repository.findAllByColumnAndParameters("name_en", searchParams);
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());		
	}

}
