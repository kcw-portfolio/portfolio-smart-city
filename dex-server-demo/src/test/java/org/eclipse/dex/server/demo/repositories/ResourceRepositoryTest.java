package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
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

public class ResourceRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(ResourceRepositoryTest.class);
	
	private static TestContainerUtil testContainerUtil;

	private static ResourceRepository repository;	
	
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {		
			repository = RepositoryInterceptor.generateRepository(ResourceRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
		      		        
			repository = RepositoryInterceptor.generateRepository(ResourceRepository.class, testContainerUtil.getSessionFactory());         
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
		List<ResourceDefinition> result = (List<ResourceDefinition>) repository.findAll(null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
	}

	@Test
	public void testFindAllByObjectId() {
		boolean validate = true;
		
		List<ResourceDefinition> result = (List<ResourceDefinition>) repository.findAllByIdOfObject(20801, null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(ResourceDefinition r : result) {
			if(r.getObject().getId() != 20801) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);	
	}
	
	@Test
	public void testFindAllByObjectIdWithParam() {
		SearchParam param = new SearchParam();
		param.setTarget(new String[] {"name"});
//		param.setKeyword("Sensor");
		param.setKeyword(new String[] {"Sensor"});
		param.setPage("1");
		param.setLimit("2");
		
		ResultDataTable result = repository.findAllByIdOfObject(20801, param);
		
		assertNotNull(result);
		assertTrue(result.getTotal() != 0);
		assertFalse(result.getData().isEmpty());
	}

	@Test
	public void testFindOneByObjectIdAndId() {
		ResourceDefinition result = repository.findOneByIdOfObjectAndId(20801, 5700);
		
		assertNotNull(result);
		assertEquals(20801, result.getObject().getId().intValue());
		assertEquals(5700, result.getId().intValue());
	}

	@Test
	public void testDeleteByObjectIdAndId() {
		repository.deleteByIdOfObjectAndId(20801, 5701);
	}
	
	@Test
	public void testDeleteByObjectIdAndIdIn() {
		repository.deleteByIdOfObjectAndIdIn(20802, Arrays.asList(new Integer[] {5700, 5701}));
	}

	@Test
	public void testInsert() {
		ResourceDefinition newItem = new ResourceDefinition();
		ObjectDefinition parent = new ObjectDefinition(20801);
		parent.setSeq(2l);
		
		newItem.setId(4444);
		newItem.setObject(parent);		
		
		ResourceDefinition result = repository.insert(newItem);
		
		assertNotNull(result);
		assertEquals(20801, result.getObject().getId().intValue());
		assertEquals(4444, result.getId().intValue());
	}

	@Test
	public void testUpdate() throws Exception {
		ResourceDefinition updateItem = new ResourceDefinition();
		ObjectDefinition parent = new ObjectDefinition(20802);
		parent.setSeq(3l);
		
		updateItem.setSeq(1l);
		updateItem.setId(5700);
		updateItem.setName("newName");
		updateItem.setObject(parent);
		
		ResourceDefinition result = repository.update(updateItem);
		
		assertNotNull(result);
		assertEquals(20802, result.getObject().getId().intValue());
		assertEquals(5700, result.getId().intValue());
		assertEquals("newName", result.getName());
	}

	@Test
	public void testDelete() throws Exception {
		ResourceDefinition delete = new ResourceDefinition();
		ResourceDefinition exist = null;	
		
		
		ObjectDefinition parent = new ObjectDefinition(31002);
		parent.setSeq(11l);
		
		delete.setId(4);
		delete.setSeq(39l);
		delete.setObject(parent);
		
		
		
		repository.delete(delete);
		
		exist = repository.findOneByIdOfObjectAndId(31002, 4);
		assertEquals(null, exist);		
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"2", "3"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<ResourceDefinition> result = repository.findMatched("id", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(ResourceDefinition d : result) {
			if(!searchKeyList.contains(String.valueOf(d.getId()))) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<ResourceDefinition>> find = repository.findAllByColumnAndParameters("id", new String[]{"2", "3"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
