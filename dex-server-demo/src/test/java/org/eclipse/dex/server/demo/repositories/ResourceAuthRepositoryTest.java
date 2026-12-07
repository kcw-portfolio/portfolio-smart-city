package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.eclipse.dex.server.demo.db.models.ResourcePermission;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResourceAuthRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(ResourceAuthRepositoryTest.class);
	
	private static TestContainerUtil testContainerUtil;

	private static ResourceAuthRepository repository;	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {	        
		if(AllRepositoryTest.INTEGRATED_MODE) {	
			repository = RepositoryInterceptor.generateRepository(ResourceAuthRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
			    		        
			repository = RepositoryInterceptor.generateRepository(ResourceAuthRepository.class, testContainerUtil.getSessionFactory());         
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

	// ObjectPermission 의 DeleteAll 테스트 때문에 통과 불가
	@Test
	public void testFindAllByObjectAuthId() {
		boolean validate = true;
		
		List<ResourcePermission> result = (List<ResourcePermission>) repository.findAllByObjectAuthId(9999).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(ResourcePermission r : result) {
			if(r.getObjectAuthId() != 9999) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindOneByObjectAuthIdAndId() {
		ResourcePermission result = repository.findOneByObjectAuthIdAndId(9999, 5700);

		assertNotNull(result);
		assertEquals(9999, result.getObjectAuthId().intValue());
		assertEquals(5700, result.getId().intValue());
	}

	@Test
	public void testDeleteByObjectAuthIdAndId() {
		repository.deleteByObjectAuthIdAndId(9999, 23232);
	}

	@Test
	public void testInsertOrUpdate() throws Exception {
		ResourcePermission newItem = new ResourcePermission();
		newItem.setId(11111);
		newItem.setObjectAuthId(9999);
		
		ResourcePermission updateItem = new ResourcePermission();
		updateItem.setId(5700);
		updateItem.setObjectAuthId(9999);
		updateItem.setCreate(777);
		
		ResourcePermission result = repository.insertOrUpdate(newItem);
		
		assertNotNull(result);
		assertEquals(9999, result.getObjectAuthId().intValue());
		assertEquals(11111, result.getId().intValue());	
		
		result = repository.insertOrUpdate(updateItem);
		
		assertNotNull(result);
		assertEquals(9999, result.getObjectAuthId().intValue());
		assertEquals(5700, result.getId().intValue());
		assertEquals(777, result.getCreate().intValue());
	}

	@Test
	public void testInsertOrUpdateMulti() throws Exception {
		ResourcePermission newItem = new ResourcePermission();
		newItem.setId(22222);
		newItem.setObjectAuthId(9999);
		
		List<ResourcePermission> targets = Arrays.asList(new ResourcePermission[] {
				newItem
		});
		
		List<ResourcePermission> result = repository.insertOrUpdateMulti(2323, targets);
		
		assertNotNull(result);
		assertFalse(result.isEmpty());	
	}

	@Test
	public void testFindAll() {
		List<ResourcePermission> result = (List<ResourcePermission>) repository.findAll(null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
	}

	@Test
	public void testInsert() {
		ResourcePermission newItem = new ResourcePermission();
		newItem.setId(8888);
		newItem.setObjectAuthId(9999);
		
		ResourcePermission result = repository.insert(newItem);
		
		assertNotNull(result);
		assertEquals(9999, result.getObjectAuthId().intValue());
		assertEquals(8888, result.getId().intValue());
	}

	@Test
	public void testUpdate() throws Exception {
		ResourcePermission update = new ResourcePermission();
		update.setId(5703);
		update.setObjectAuthId(9999);
		update.setDiscover(7000);
		
		ResourcePermission result = repository.update(update);
		
		assertNotNull(result);
		assertEquals(5703, result.getId().intValue());
		assertEquals(9999, result.getObjectAuthId().intValue());
		assertEquals(7000, result.getDiscover().intValue());
		
	}

	@Test
	public void testDelete() throws Exception {
		ResourcePermission delete = new ResourcePermission();
		ResourcePermission exist = null;
		
		delete.setObjectAuthId(9999);
		delete.setId(5702);
		
		repository.delete(delete);
		
		exist = repository.findOneByObjectAuthIdAndId(9999, 5702);
		
		assertEquals(null, exist);		
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"5701"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<ResourcePermission> result = repository.findMatched("id", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(ResourcePermission d : result) {
			if(!searchKeyList.contains(String.valueOf(d.getId()))) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<ResourcePermission>> find = repository.findAllByColumnAndParameters("id", new String[]{"5701"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
