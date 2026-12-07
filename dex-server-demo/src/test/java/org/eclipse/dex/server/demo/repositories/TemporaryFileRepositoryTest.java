package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.TemporaryFile;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TemporaryFileRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(TemporaryFileRepositoryTest.class);	
	
	private static TestContainerUtil testContainerUtil;
	
	private static TemporaryFileRepository repository;		

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(TemporaryFileRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();		
		      		        
			repository = RepositoryInterceptor.generateRepository(TemporaryFileRepository.class, testContainerUtil.getSessionFactory());         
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
		SearchParam searchParam = new SearchParam();	
		List<TemporaryFile> result = (List<TemporaryFile>) repository.findAll(searchParam).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
	}
	
	@Test
	public void testFindAllWithPaging() {
		SearchParam searchParam = new SearchParam();
		searchParam.setPage("1");
		searchParam.setLimit("2");
				
		ResultDataTable result = repository.findAll(searchParam);
		
		assertNotNull(result);
		assertTrue(result.getTotal() >= 2);
		assertEquals(2, result.getData().size());
	}	

	@Test
	public void testFindOneByKeyString() {
		TemporaryFile result = repository.findOneByKey("firmware1");
		
		assertNotNull(result);
		assertEquals("firmware1", result.getSetKey());
	}

	@Test
	public void testCountByKey() {
		long result = repository.countByKey("firmware1");		
		assertEquals(1l, result);
	}

	@Test
	public void testFindAllByKeyIn() {
		boolean validate = true;
		
		String[] params = new String[] {"firmware1", "firmware2"};
		List<String> paramsToList = Arrays.asList(params);
		
		List<TemporaryFile> result = (List<TemporaryFile>) repository.findAllByKeyIn(paramsToList).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(TemporaryFile f : result) {
			if(!paramsToList.contains(f.getSetKey())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testDeleteByKey() {
		
		String targetKey = "firmware3";
		
		repository.deleteByKey(targetKey,null);
		
		TemporaryFile exist = repository.findOneByKey(targetKey);
		
		assertEquals(null, exist);
	}

	@Ignore
	@Test
	public void testDeleteFileTemporaryPeriod() {
		fail("Not yet implemented");		
	}

	@Test
	public void testInsertT() {
		TemporaryFile insert = new TemporaryFile("insert");
		
		TemporaryFile result = repository.insert(insert);
		
		assertNotNull(result);
		assertEquals("insert", result.getSetKey());
	}

	@Test
	public void testUpdate() throws Exception {
		TemporaryFile update = new TemporaryFile("firmware2");
		update.setNote("update");
		
		TemporaryFile result = repository.update(update);
		
		assertNotNull(result);
		assertEquals("update", update.getNote());
	}

	@Test
	public void testDelete() throws Exception {
		TemporaryFile delete = new TemporaryFile("firmware3");
		repository.delete(delete);
	}

	@Test
	public void testFindMatched() {
		boolean validate = true;
		String[] params = new String[] {"firmware1.bin"};
		List<String> paramsToList = Arrays.asList(params);
		
		List<TemporaryFile> result = repository.findMatched("name", params);
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(TemporaryFile i : result) {
			if(!paramsToList.contains(i.getName())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<TemporaryFile>> find = repository.findAllByColumnAndParameters("key", new String[]{"firmware4"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
