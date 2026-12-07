package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.db.models.UserPermission;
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

public class UserPermissionRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(UserPermissionRepositoryTest.class);
	
	private static TestContainerUtil testContainerUtil;

	private static UserPermissionRepository repository;		

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(UserPermissionRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
		   		        
			repository = RepositoryInterceptor.generateRepository(UserPermissionRepository.class, testContainerUtil.getSessionFactory());         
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
		UserPermission result = repository.findOneById("lwm2m");
		
		assertNotNull(result);
		assertEquals("lwm2m", result.getId());	
	}

	@Test
	public void testFindOneBySeq() {
		UserPermission result = repository.findOneBySeq(1l);
		
		assertNotNull(result);
		assertEquals(1l, result.getSeq().longValue());
	}

	@Test
	public void testFindOneByIdAndName() {
		UserPermission result = repository.findOneByIdAndName("test/access", "test");
		
		assertNotNull(result);
		assertEquals("test/access", result.getId());	
		assertEquals("test", result.getName());	
	}

	@Test
	public void testFindAllBySeqIn() throws TestException {		
		List<Long> searchKeyList = Arrays.asList(new Long[] {1l, 2l, 3l});		
		List<UserPermission> result = (List<UserPermission>) repository.findAllBySeqIn(searchKeyList).getData();
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(UserPermission d : result) {
			if(!searchKeyList.contains(d.getSeq())) {
				throw new TestException(TestException.KEY_NOT_MATCH);
			}
		}
	}

	@Test
	public void testCountById() {
		long result = repository.countById("test/access");		
		assertEquals(1, result);
	}

	@Test
	public void testDeleteBySeqIn() {
		List<Long> deleteTargets = Arrays.asList(new Long[] {11l, 12l});
		List<Long>exist = null;
		
		repository.deleteBySeqIn(deleteTargets);
		
		exist = (List<Long>) repository.findAllBySeqIn(deleteTargets).getData();
		
		assertEquals(true, exist.isEmpty());		
	}

	@Test
	public void testDeleteByIdIn() {
		repository.deleteByIdIn(Arrays.asList(new String[] {"user/level/delete"}));
	}

	@Test
	public void testFindAll() {
		List<UserPermission> result = (List<UserPermission>) repository.findAll(null).getData();
		
		assertNotNull(result);	
	}
	
	@Test
	public void testFindAuthRightListWithPaging() throws Exception {
		SearchParam param = new SearchParam();
		param.setPage("1");
		param.setLimit("2");	
		
		ResultDataTable result = repository.findAll(param);
		
		assertNotNull(result);	
		assertTrue(result.getTotal() > 1);
		assertEquals(2, result.getData().size());
		
	}

	@Test
	public void testInsert() {
		UserPermission newItem = new UserPermission();
		newItem.setId("test");
		newItem.setName("test");
		newItem.setScript("테스트 권한");		
				
		UserPermission result = repository.insert(newItem);
		
		assertNotNull(result);
		assertEquals(newItem.getId(), result.getId());
		assertEquals(newItem.getName(), result.getName());
		assertEquals(newItem.getScript(), result.getScript());	
	}

	@Test
	public void testUpdate() throws Exception {
		UserPermission updateItem = new UserPermission();		
		updateItem.setSeq(1l);
		updateItem.setScript("스크립트 변경");		
				
		UserPermission result = repository.update(updateItem);
		
		assertNotNull(result);
		assertEquals(updateItem.getSeq(), result.getSeq());
		assertEquals(updateItem.getScript(), result.getScript());	
	}

	@Test
	public void testDelete() throws Exception {
		UserPermission delete = new UserPermission();
		UserPermission exist = null;
		
		delete.setSeq(10l);
		
		repository.delete(delete);
		
		exist = repository.findOneBySeq(10l);
		
		assertEquals(null, exist);
	}

	@Test
	public void testFindMatched() throws TestException {		
		String[] searchKeys = new String[]{"User"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<UserPermission> result = repository.findMatched("name_en", searchKeys);	
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(UserPermission d : result) {
			if(!searchKeyList.contains(String.valueOf(d.getName_en()))) {
				throw new TestException(TestException.KEY_NOT_MATCH);
			}
		}
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		String[] searchParams = new String[]{"1", "2"};
		
		Map<Object, List<UserPermission>> find = repository.findAllByColumnAndParameters("seq", searchParams);
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());	
	}

}
