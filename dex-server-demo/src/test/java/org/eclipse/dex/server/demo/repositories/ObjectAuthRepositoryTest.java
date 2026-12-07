package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.OptimisticLockException;

import org.eclipse.dex.server.demo.db.models.ObjectPermission;
import org.eclipse.dex.server.demo.db.models.ObservationInfo;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ObjectAuthRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(ObjectAuthRepositoryTest.class);	

	private static ObjectAuthRepository repository;
	
	private static TestContainerUtil testContainerUtil;	
	
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {		
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(ObjectAuthRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
					        
			repository = RepositoryInterceptor.generateRepository(ObjectAuthRepository.class, testContainerUtil.getSessionFactory());         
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
	public void testFindAll() {
		List<ObjectPermission> result = (List<ObjectPermission>) repository.findAll(null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());		
	}

	@Test
	public void testFindOneById() {
		ObjectPermission result = repository.findOneById(9999);
		
		assertNotNull(result);
		assertEquals(9999, result.getId().intValue());
	}

	@Test
	public void testInsertOrUpdate() throws Exception {
		ObjectPermission result = null;
		ObjectPermission updateItem = new ObjectPermission();
		ObjectPermission newItem = new ObjectPermission();
		
		updateItem.setId(9999);	
		newItem.setId(20000);
		
		result = repository.insertOrUpdate(updateItem);
		
		assertNotNull(result);
		assertEquals(9999, result.getId().intValue());
		
		result = repository.insertOrUpdate(newItem);
		
		assertNotNull(result);
		assertEquals(20000, result.getId().intValue());
	}

	@Test
	public void testInsertOrUpdateMulti() throws Exception {
		List<ObjectPermission> result = null;
		ObjectPermission updateItem = new ObjectPermission();
		ObjectPermission newItem = new ObjectPermission();
		
		updateItem.setId(9999);	
		updateItem.setWrite(100);
		
		newItem.setId(20000);
		
		result = repository.insertOrUpdateMulti(Arrays.asList(new ObjectPermission[] {
				updateItem, newItem
		}));
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		assertEquals(9999, result.get(0).getId().intValue());
		assertEquals(20000, result.get(1).getId().intValue());
		assertEquals(100, result.get(0).getWrite().intValue());
	}

	@Ignore
	@Test
	public void testDeleteDefineAuthAll() {
		// skip		
		repository.deleteDefineAuthAll();
	}

	@Test
	public void testDeleteObjectAuths() throws Exception {
		repository.deleteByIdIn(Arrays.asList( new Integer[] {10000}));
	}	

	@Test
	public void testInsert() {
		ObjectPermission newItem = new ObjectPermission();
		newItem.setId(7777);
		
		ObjectPermission inserted = repository.insert(newItem);
		assertNotNull(inserted);
		assertEquals(7777, inserted.getId().intValue());
	}

	@Test
	public void testUpdate() throws Exception {
		ObjectPermission updateItem = new ObjectPermission();
		updateItem.setId(9999);
		updateItem.setDelete(999);
		
		ObjectPermission result = repository.update(updateItem);
		
		assertNotNull(result);
		assertEquals(999, result.getDelete().intValue());
	}

	@Test
	public void testDelete() throws Exception {
		
		ObjectPermission delete = new ObjectPermission();
		delete.setId(20000);
		
		repository.delete(delete);
		
		ObjectPermission exist = repository.findOneById(20000);
		assertEquals(null, exist);
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"9999"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<ObjectPermission> result = repository.findMatched("id", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(ObjectPermission d : result) {
			if(!searchKeyList.contains(String.valueOf(d.getId()))) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<ObjectPermission>> find = repository.findAllByColumnAndParameters("id", new String[]{"9999"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
