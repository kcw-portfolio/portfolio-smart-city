package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.Firmware;
import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.hibernate.Session;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HierarchyGroupRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(HierarchyGroupRepositoryTest.class);	
	
	private static TestContainerUtil testContainerUtil;
	
	private static HierarchyGroupRepository repository;			

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {      
		if(AllRepositoryTest.INTEGRATED_MODE) {		
			repository = RepositoryInterceptor.generateRepository(HierarchyGroupRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();			
			     
			repository = RepositoryInterceptor.generateRepository(HierarchyGroupRepository.class, testContainerUtil.getSessionFactory());         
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
	public void testFindOneById() {
		HierarchyGroup result = repository.findOneById("domains", null);
		assertNotNull(result);
	}

	@Test
	public void testFindOneBySeq() {
		HierarchyGroup result = repository.findOneBySeq(1l, null);
		assertNotNull(result);
	}	

	@Test
	public void testFindAll() {
		ResultDataTable result = repository.findAll(null);
		
		assertNotNull(result);
		assertEquals(0, result.getTotal());		
		assertFalse(result.getData().isEmpty());
	}

	@Test
	public void testInsertT() {
		HierarchyGroup insert = new HierarchyGroup("insert");
		insert.setMaxDepth(0l);
		
		HierarchyGroup inserted = repository.insert(insert);
		
		assertNotNull(inserted);
		assertNotNull(inserted.getSeq());
	}

	@Test
	public void testUpdate() throws Exception {
		HierarchyGroup update = new HierarchyGroup(1l);
		update.setId("domains");
		update.setName("newName");
		update.setMaxDepth(10l);
//		update.setUnclassified(new HierarchyItem(1l));
		
		HierarchyGroup updated = repository.update(update);
		
		assertNotNull(updated);
		assertEquals(update.getName(), updated.getName());
		assertEquals(update.getMaxDepth(), updated.getMaxDepth());
	}

	@Test
	public void testDeleteT() {
		Session session = repository.getSessionFactory().openSession();
		session.beginTransaction();
		
		try {
			HierarchyGroup delete = repository.findOneBySeq(2l, session);    
			repository.delete(delete, session);
			
			session.getTransaction().commit();
			
			assertNull(repository.findOneBySeq(2l, session));
		}finally {
			session.close();
		}
	}

	@Test
	public void testFindMatched() {
		String[] searchValues = new String[] {"domains"};
		List<HierarchyGroup> result = repository.findMatched("id", searchValues);
		
		assertNotNull(result);
		assertEquals(searchValues.length, result.size());
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<HierarchyGroup>> find = repository.findAllByColumnAndParameters("seq", new String[]{"1"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}

}
