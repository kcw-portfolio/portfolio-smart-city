package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.Firmware;
import org.eclipse.dex.server.demo.db.models.IntegratedFile;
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

public class IntegratedFileRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(IntegratedFileRepositoryTest.class);	
	
	private static TestContainerUtil testContainerUtil;
	
	private static IntegratedFileRepository repository;	
	
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(IntegratedFileRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();		
		      		        
			repository = RepositoryInterceptor.generateRepository(IntegratedFileRepository.class, testContainerUtil.getSessionFactory());         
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
		List<IntegratedFile> result = (List<IntegratedFile>) repository.findAll(searchParam).getData();
		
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
		IntegratedFile result = repository.findOneByKey("firmware3");
		
		assertNotNull(result);
		assertEquals("firmware3", result.getSetKey());
	}	

	@Test
	public void testCountByKey() {
		Long result = repository.countByKey("firmware3");
		
		assertNotNull(result);
		assertEquals(1l, result.longValue());
	}

	@Test
	public void testInsert() {
		IntegratedFile newItem = new IntegratedFile("insert");
		
		IntegratedFile result = repository.insert(newItem);
		
		assertNotNull(result);
		assertEquals("insert", result.getSetKey());
	}

	@Test
	public void testUpdateT() throws Exception {
		IntegratedFile update = repository.findOneByKey("firmware3");
		update.setFileExt("update");
		
		IntegratedFile result = repository.update(update);		
		
		assertNotNull(result);
		assertEquals("update", update.getFileExt());
	}

	@Test
	public void testDelete() throws Exception {
		IntegratedFile delete = new IntegratedFile("firmware4");
		Firmware associateFirmware = new Firmware();
		associateFirmware.setPackageFile(delete);
		associateFirmware.setSeq(4l);
		
		delete.setFirmware(associateFirmware);	
//		IntegratedFile delete = repository.findOneByKey("firmware4");
		repository.delete(delete);
	}

	@Test
	public void testFindMatched() {
		boolean validate = true;
		String[] params = new String[] {"firmware1.bin"};
		List<String> paramsToList = Arrays.asList(params);
		
		List<IntegratedFile> result = repository.findMatched("name", params);
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(IntegratedFile i : result) {
			if(!paramsToList.contains(i.getName())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		String[] searchParams = new String[]{"firmware4"};
		
		Map<Object, List<IntegratedFile>> find = repository.findAllByColumnAndParameters("key", searchParams);
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());	
	}

}
