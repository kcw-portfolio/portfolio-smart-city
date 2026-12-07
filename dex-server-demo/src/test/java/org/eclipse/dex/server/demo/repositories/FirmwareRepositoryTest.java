package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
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

public class FirmwareRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(FirmwareRepositoryTest.class);	
	
	private static TestContainerUtil testContainerUtil;
	
	private static FirmwareRepository repository;		

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(FirmwareRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();		
		      		        
			repository = RepositoryInterceptor.generateRepository(FirmwareRepository.class, testContainerUtil.getSessionFactory());         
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
		List<Firmware> result = (List<Firmware>) repository.findAll(searchParam).getData();
		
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
	public void testFindOneBySeq() {
		Firmware result = repository.findOneBySeq(1l);
		
		assertNotNull(result);
		assertEquals(1l, result.getSeq().longValue());
	}

	@Test
	public void testFindAllBySeqInListOfLong() {
		List<Long> targets = Arrays.asList(new Long[] {1l, 2l});
		
		boolean validate = true;
		ResultDataTable result = repository.findAllBySeqIn(targets);
		
		assertNotNull(result);
		assertEquals(false, result.getData().isEmpty());
		
		for(Firmware f : (List<Firmware>)result.getData()) {
			if(!targets.contains(f.getSeq())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testDeleteBySeqIn() {
		List<Long> seqList = Arrays.asList(new Long[] {3l, 30l});
		repository.deleteBySeqIn(seqList);
		
		assertTrue(repository.findAllBySeqIn(seqList).getData().isEmpty());
	}

	@Test
	public void testInsertT() {
		String key = "insert";
		Firmware insert = new Firmware();
		IntegratedFile inner = new IntegratedFile();
		inner.setSetKey(key);
		
		insert.setVersion(key);
		insert.setPackageFile(inner);
		
		Firmware result = repository.insert(insert);
		
		assertNotNull(result);
		assertNotNull(result.getSeq());
		assertEquals(key, result.getVersion());
	}

	@Test
	public void testUpdate() throws Exception {
		Firmware update = new Firmware();
		IntegratedFile inner = new IntegratedFile();
		inner.setSetKey("fimrware2");
		
		update.setSeq(2l);
		update.setVersion("firmware2_update");
		update.setPackageFile(inner);
		// 파일이 존재하지 않으면 insert 되고 있음 integratedfile
		Firmware result = repository.update(update);
		
		assertNotNull(result);
		assertEquals(2l, result.getSeq().longValue());
		assertEquals("firmware2_update", result.getVersion());	
	}

	@Test
	public void testDelete() throws Exception {
		Firmware delete = new Firmware();
		delete.setSeq(5l);
		
		repository.delete(delete);
		
		assertNull(repository.findOneBySeq(5l));
	}

	@Test
	public void testFindMatched() {
		String[] parameters = new String[] {"firmware1", "firmware2"};
		List<String> parametersToList = Arrays.asList(parameters);
		
		boolean validate = true;
		
		List<Firmware> result = repository.findMatched("packageFile.key", parameters);
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(Firmware f : result) {
			if(!parametersToList.contains(f.getPackageFile().getSetKey())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);	
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<Firmware>> find = repository.findAllByColumnAndParameters("seq", new String[]{"1"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
