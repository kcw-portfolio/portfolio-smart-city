package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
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

public class ObjectRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(ObjectRepositoryTest.class);

	private static ObjectRepository repository;
	
	private static TestContainerUtil testContainerUtil;	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(ObjectRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
					        
			repository = RepositoryInterceptor.generateRepository(ObjectRepository.class, testContainerUtil.getSessionFactory());         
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
		List<ObjectDefinition> result = (List<ObjectDefinition>) repository.findAll(null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());		
	}
	
	@Test
	public void testFindAllWithParam() {
		boolean validate = true;
		
		SearchParam param = new SearchParam();
		param.setTarget(new String[]{"name"});
//		param.setKeyword("IPSO");
		param.setKeyword(new String[] {"IPSO"});
		param.setPage("1");
		param.setLimit("2");
		
		ResultDataTable result = repository.findAll(param);
		
		assertNotNull(result);
		assertTrue(result.getTotal() != 0);
		assertFalse(result.getData().isEmpty());
		
		for(ObjectDefinition d : (List<ObjectDefinition>)result.getData()) {
			if(!d.getName().contains("IPSO")) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindOneById() {
		ObjectDefinition result = repository.findOneById(20801);
		
		assertNotNull(result);
		assertEquals(20801, result.getId().intValue());
	}

	@Test
	public void testFindAllByIdIn() throws GwanakException {
		List<Integer> searchParameters = Arrays.asList(new Integer[] {31004, 31005});
		List<ObjectDefinition> result = (List<ObjectDefinition>) repository.findAllByIdIn(searchParameters).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(ObjectDefinition o : result) {
			if(!searchParameters.contains(o.getId())) {
				throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Invalid result");
			}
		}
	}

	@Test
	public void testDeleteAll() throws Exception {
		repository.deleteByIdIn(Arrays.asList(new Integer[] {
				20902
		}));
	}

	@Test
	public void testInsert() {
		ObjectDefinition newItem = new ObjectDefinition();
		newItem.setId(7878);
		newItem.setInstancetype("single");
		newItem.setMandatory(false);
		newItem.setName("Insert Test");
		newItem.setVersion("1.0");
		
		ObjectDefinition result = repository.insert(newItem);
		assertNotNull(result);
		assertEquals(7878, result.getId().intValue());
		assertEquals("single", result.getInstancetype());
	}

	@Test
	public void testUpdate() throws Exception {
		ObjectDefinition updateItem = new ObjectDefinition();
		updateItem.setSeq(2l);
		updateItem.setId(20801);		
		updateItem.setVersion("1.1");	
		
		ObjectDefinition result = repository.update(updateItem);
		assertNotNull(result);
		assertEquals(20801, result.getId().intValue());
		assertEquals("1.1", result.getVersion());
	}

	@Test
	public void testDelete() throws Exception {
		ObjectDefinition delete = new ObjectDefinition();
		delete.setSeq(1l);
		delete.setId(40000);
		
		repository.delete(delete);
		
		ObjectDefinition exist = repository.findOneById(delete.getId());
		
		assertEquals(null, exist);
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"31003"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<ObjectDefinition> result = repository.findMatched("id", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(ObjectDefinition d : result) {
			if(!searchKeyList.contains(String.valueOf(d.getId()))) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<ObjectDefinition>> find = repository.findAllByColumnAndParameters("id", new String[]{"31005", "31004"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
