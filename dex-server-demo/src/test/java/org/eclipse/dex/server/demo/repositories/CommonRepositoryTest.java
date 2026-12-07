package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.OptimisticLockException;

import org.eclipse.dex.server.demo.db.models.Setting;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CommonRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(CommonRepositoryTest.class);	
	
	private static TestContainerUtil testContainerUtil;
	
	private static CommonRepository repository;		

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {      
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(CommonRepository.class);         
		}else {			
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
		    		        
			repository = RepositoryInterceptor.generateRepository(CommonRepository.class, testContainerUtil.getSessionFactory());         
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
	public void testFindAllByClassification() {
		ResultDataTable result = repository.findAllByClassification("LWM2M");		
		boolean validate = true;
		
		assertNotNull(result);
		assertEquals(0, result.getTotal());	
		
		for(Setting s : (List<Setting>)result.getData()) {
			if(!s.getClassification().equals("LWM2M")) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);	
	}

	@Test
	public void testFindOneByClassificationAndKey() {
		Setting result = repository.findOneByClassificationAndKey("DB", "setting");
		
		assertNotNull(result);
		assertEquals("DB", result.getClassification());
		assertEquals("setting", result.getSetKey());
	}
	
	@Test
	public void testFindOneByClassificationAndKeyFail() {
		Setting result = repository.findOneByClassificationAndKey("NON_EXIST", "NOT_EXIST_KEY");
		assertNull(result);
	}

	@Test
	public void testFindOneBySeq() {
		Setting result = repository.findOneBySeq(1);
		
		assertNotNull(result);
		assertEquals(1, result.getSeq().longValue());
	}
	
	@Test
	public void testFindOneBySeqFail() {
		Setting result = repository.findOneBySeq(123123111);
		assertNull(result);
	}

	@Test
	public void testDeleteBySeq() {		
		repository.deleteBySeq(0l);
	}

	@Test
	public void testDeleteByClassification() {
		Setting insert = new Setting("DELETE_BY_CLASSIFICATION", "deletekey", null, null, null, null, null, null, null, null, null, null, null); 		  
		Setting inserted = repository.insert(insert);
		
		repository.deleteByClassification(inserted.getClassification());
	}

	@Test
	public void testDeleteByClassificationAndKey() {
		Setting insert = new Setting("DELETE_BY_CLASSIFICATION_AND_KEY", "deletekey", null, null, null, null, null, null, null, null, null, null, null); 		  
		Setting inserted = repository.insert(insert);		
		
		repository.deleteByClassificationAndKey(inserted.getClassification(), inserted.getSetKey());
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
		Setting insert = new Setting("TEST", "testkey", null, null, null, null, null, null, null, null, null, null, null); 				  
		Setting inserted = repository.insert(insert);
		
		assertNotNull(inserted.getSeq());
	}

	@Test
	public void testUpdate() throws Exception {
		Setting update = new Setting();
		Setting result;
		
		update.setSeq(2l);
		update.setClassification("newClassification");
		update.setSetKey("newKey");
		update.setAttribute3("update1_test");
		
		result = repository.update(update);
		
		assertNotNull(result);
		assertEquals(update.getAttribute3(), result.getAttribute3());
	}
	
	@Test(expected = OptimisticLockException.class)
	public void testUpdateFail() throws Exception {
		Setting update = new Setting();
		Setting result;
		
		update.setSeq(234343434l);
		update.setClassification("fail");
		update.setSetKey("fail");		
		
		result = repository.update(update);
	}

	@Test
	public void testDelete() throws Exception {
		Setting delete = new Setting();
		
		delete.setSeq(1l); // test1
		
		repository.delete(delete);
		
		Setting exist = repository.findOneBySeq(delete.getSeq());		
	
		assertEquals(null, exist);
	}

	@Test
	public void testFindMatched() {
		List<Setting> result = repository.findMatched("classification", new String[]{"LwM2M"});
		
		assertFalse(result.isEmpty());		
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<Setting>> find = repository.findAllByColumnAndParameters("seq", new String[]{"1"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
