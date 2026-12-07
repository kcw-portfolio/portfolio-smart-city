package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.demo.db.models.ObservationInfo;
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

public class ObservationInfoRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(ObservationInfoRepositoryTest.class);	

	private static ObservationInfoRepository repository;
	
	private static TestContainerUtil testContainerUtil;	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {	
		if(AllRepositoryTest.INTEGRATED_MODE) {	
			repository = RepositoryInterceptor.generateRepository(ObservationInfoRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
		 		        
			repository = RepositoryInterceptor.generateRepository(ObservationInfoRepository.class, testContainerUtil.getSessionFactory());         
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
	public void testFindOneByObservationInfoId() {
		ObservationInfo result = repository.findOneBySeq(1l);
		
		assertNotNull(result);
		assertEquals(1l, result.getSeq().longValue());
	}

	@Test
	public void testFindOneByEndpointAndPath() {
		ObservationInfo search = new ObservationInfo("test", "/3303/0/5700");
		
		ObservationInfo result = repository.findOneByEndpointAndPath(search.getEndpoint(), search.getPath());
		
		assertNotNull(result);
		assertEquals(search.getEndpoint(), result.getEndpoint());
		assertEquals(search.getPath(), result.getPath());		
	}

	@Test
	public void testFindAllByEndpoint() {
		SearchParam param = new SearchParam();

		param.setPage("1");
		param.setLimit("2");
	
		ResultDataTable result = repository.findAllByEndpoint("test", param);
		boolean validate = true;
		
		assertNotNull(result);
		assertTrue(result.getTotal() != 0);
		assertFalse(result.getData().isEmpty());
		
		for(ObservationInfo o : (List<ObservationInfo>)result.getData()) {
			if(!o.getEndpoint().equals("test")) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testDeleteByEndpoint() {
		repository.deleteByEndpoint("delete2");
	}	

	@Test
	public void testDeleteByObservationInfoId() {		
		repository.deleteBySeq(3l);
	}

	@Test
	public void testDeleteByObservationInfoIdIn() {
		repository.deleteBySeqIn(Arrays.asList(new Long[] {4l,5l}));
	}

	@Test
	public void testFindAll() {
		List<ObservationInfo> result = (List<ObservationInfo>) repository.findAllByEndpoint("test", null).getData();
		boolean validate = true;
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(ObservationInfo o : result) {
			if(!o.getEndpoint().equals("test")) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);		
	}

	@Test
	public void testInsert() {
		ObservationInfo newItem = new ObservationInfo("insert", "/3303/0/5700");
		
		ObservationInfo result = repository.insert(newItem);
		
		assertNotNull(result);
		assertNotNull(result.getSeq());
		assertEquals(newItem.getEndpoint(), result.getEndpoint());
		assertEquals(newItem.getPath(), result.getPath());		
	}

	@Test
	public void testUpdate() throws Exception {
		ObservationInfo update = new ObservationInfo(9l, "update_test", "/3304/0/5700", false, false);
		
		ObservationInfo result = repository.update(update);
		
		assertNotNull(result);
		assertEquals(9l, update.getSeq().longValue());
		assertEquals("/3304/0/5700", update.getPath());
	}

	@Test
	public void testDelete() throws Exception {
		List<ObservationInfo> list = (List<ObservationInfo>) repository.findAll(null).getData();
		
		ObservationInfo delete = new ObservationInfo();
		delete.setSeq(8l);	
		
		repository.delete(delete);
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"test"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<ObservationInfo> result = repository.findMatched("endpoint", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(ObservationInfo d : result) {
			if(!searchKeyList.contains(d.getEndpoint())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}
	

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<ObservationInfo>> find = repository.findAllByColumnAndParameters("endpoint", new String[]{"test"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
