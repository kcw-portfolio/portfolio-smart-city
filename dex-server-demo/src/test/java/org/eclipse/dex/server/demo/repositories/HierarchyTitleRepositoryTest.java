package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyTitle;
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

public class HierarchyTitleRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(HierarchyTitleRepositoryTest.class);	

	private static HierarchyTitleRepository repository;
	
	private static TestContainerUtil testContainerUtil;	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(HierarchyTitleRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
		    		        
			repository = RepositoryInterceptor.generateRepository(HierarchyTitleRepository.class, testContainerUtil.getSessionFactory());         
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
	public void testFindOneBySeq() {
		HierarchyTitle result = repository.findOneBySeq(2l, null);
		assertNotNull(result);
	}

	@Test
	public void testFindOneByIdOfGroupAndSeq() {
		HierarchyTitle result = repository.findOneByIdOfGroupAndSeq("domains", 2l);
		assertNotNull(result);
	}

	@Test
	public void testFindOneByIdOfGroupAndDepth() {
		HierarchyTitle result = repository.findOneByIdOfGroupAndDepth("domains", 2);
		
		assertNotNull(result);
		assertEquals("domains", result.getGroup().getId());
		assertEquals(2, result.getDepth().longValue());
	}

	@Test
	public void testFindAllByIdOfGroup() {
		List<HierarchyTitle> result = (List<HierarchyTitle>) repository.findAllByIdOfGroup("domains", null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());		
	}

	@Test
	public void testGetMaxDepthByIdOfGroup() {
		long result = repository.getMaxDepthByIdOfGroup("domains");
		assertTrue(result != 0);
	}

	@Test
	public void testDeleteBySeq() {
		repository.deleteBySeq(1l);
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
		HierarchyTitle target = new HierarchyTitle(new HierarchyGroup(1l), (long) 10);
		target.setName("testTitle");
		HierarchyTitle result = repository.insert(target);
	
		assertNotNull(result);
		assertNotNull(result.getSeq());
	}

	@Test
	public void testUpdate() throws Exception {
		HierarchyTitle target = new HierarchyTitle(new HierarchyGroup(1l), (long) 0);
		target.setSeq(2l);
		target.setName("newName");
		
		HierarchyTitle updated = repository.update(target);
		
		assertNotNull(updated);
		assertEquals("newName", updated.getName());
	}

	@Test
	public void testDelete() throws Exception {
		HierarchyTitle title = new HierarchyTitle();
		title.setSeq(4l);
		
		repository.delete(title);
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"Customer"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<HierarchyTitle> result = repository.findMatched("name", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(HierarchyTitle d : result) {
			if(!searchKeyList.contains(d.getName())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<HierarchyTitle>> find = repository.findAllByColumnAndParameters("seq", new String[]{"2"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
