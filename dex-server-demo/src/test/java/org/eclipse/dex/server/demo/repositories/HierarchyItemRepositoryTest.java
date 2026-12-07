package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.HierarchyTitle;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.hibernate.Session;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HierarchyItemRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(HierarchyItemRepositoryTest.class);

	private static HierarchyItemRepository repository;
	
	private static TestContainerUtil testContainerUtil;	
	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {	
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(HierarchyItemRepository.class);
		}else {			
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();
     		        
			repository = RepositoryInterceptor.generateRepository(HierarchyItemRepository.class, testContainerUtil.getSessionFactory());         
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
		HierarchyItem result = repository.findOneBySeq(1l, null);
		assertNotNull(result);
		assertEquals("Unallocated", result.getName());
		assertEquals(1l, result.getSeq().longValue());
	}

	@Test
	public void testFindOneByIdOfHierarchyGroupAndSeqStringLongSession() {
		Session session = repository.getSessionFactory().openSession();
		
		try {
			HierarchyItem result = repository.findOneByIdOfHierarchyGroupAndSeq("domains", 1l, session);
			assertNotNull(result);
			assertEquals("Unallocated", result.getName());
			assertEquals(1l, result.getSeq().longValue());
		}finally {
			session.close();
		}		
	}
	
	@Test
	public void testFindOneByIdOfHierarchyGroupAndSeq() {
		HierarchyItem result = repository.findOneByIdOfHierarchyGroupAndSeq("domains", 1l, null, null);
		
		assertNotNull(result);
		assertEquals("domains", result.getHierarchyGroup().getId());
		assertEquals(1l, result.getSeq().longValue());		
	}	

	@Test
	public void testFindOneByIdOfHierarchyGroupAndRootOrder() {		
		HierarchyItem result = repository.findOneByIdOfHierarchyGroupAndRootOrder("domains", 0l, null);		
		assertNotNull(result);
	}	

	@Test
	public void testFindOneByIdOfHierarchyGroupAndId() {
		HierarchyItem result = repository.findOneByIdOfHierarchyGroupAndId("domains", "Root1-1", null);		
		assertNotNull(result);
	}

	@Test
	public void testFindOneByIdOfHierarchyGroupAndNameStringString() {
		Long result = repository.findOneByIdOfHierarchyGroupAndName("domains", "Unallocated").getSeq();
		assertNotNull(result);
	}

	@Test
	public void testFindAllByIdOfHierarchyGroupAndDepth() {
		List<HierarchyItem> result = (List<HierarchyItem>) repository.findAllByIdOfHierarchyGroupAndDepth("domains", 0l, null).getData();
		boolean valid = true;
		
		assertNotNull(result);
		assertFalse(result.isEmpty());		
		
		for(HierarchyItem h : result) {
			if(!h.getHierarchyGroup().getId().equals("domains")) {
				valid = false;
				break;
			}
		}
		
		assertTrue(valid);	
	}

	@Test
	public void testFindAllByIdOfHierarchyGroupAndNameLike() {
		List<HierarchyItem> result = (List<HierarchyItem>) repository.findAllByIdOfHierarchyGroupAndNameLike("domains", "Unallo", null, null).getData();
		List<HierarchyItem> result2 = (List<HierarchyItem>) repository.findAll(null).getData();
		boolean valid = true;
		
		assertNotNull(result);
		assertFalse(result.isEmpty());		
		
		for(HierarchyItem h : result) {
			if(!h.getHierarchyGroup().getId().equals("domains") || !h.getName().contains("Unallo")) {
				valid = false;
				break;
			}
		}
		
		assertTrue(valid);	
	}

	@Test
	public void testCountBySeqIn() {
		List<Long> targets = Arrays.asList(new Long[] {
				1l, 2l, 3l
		});
		
		long result = repository.countBySeqIn(targets);
		
		assertEquals(targets.size(), result);
	}

	@Test
	public void testCountByIdOfHierarchyGroupAndId() {
		assertEquals(1l, repository.countByIdOfHierarchyGroupAndId("domains", "Root1-1").longValue());
		assertEquals(0l, repository.countByIdOfHierarchyGroupAndId("domains", "not_exist").longValue());		
	}

	@Test
	public void testGetMaxRootOrderByIdOfHierarchyGroupAndDepth() {
		long result = repository.getMaxRootOrderByIdOfHierarchyGroupAndDepth("domains", 0l, null);		
		assertEquals(5l, result);
	}

	@Test
	public void testGetMaxChildOrderByIdOfHierarchyGroupAndSeqOfParent() {
		long result = repository.getMaxChildOrderByIdOfHierarchyGroupAndSeqOfParent("domains", 7l);		
		assertEquals(5l, result);
	}
	
	@Test
	public void testDeleteByIdOfHierarchyGroupAndSeq() throws Exception {
		// Delete Root2
		repository.deleteByIdOfHierarchyGroupAndSeq("domains", 14l);		
	}

	@Test
	public void testFindOneWithItemBySeq() throws Exception {
		HierarchyItem result = repository.findOneWithItemBySeq("domains", 1l, User.class, null);
		assertNotNull(result);
		assertNotNull(result.getItems());
		assertFalse(result.getItems().isEmpty());
	}	

	@Test
	public void testGetAffectedSeqs() {
		HierarchyItem root = new HierarchyItem(new HierarchyGroup("domains"), "Root1-2");
		root.setSeq(7l);
		root.setDepth(1l);
		root.setRootOrder(2l);
		root.setChildOrder(2l);
		
		List<Long> result = repository.getAffectedSeqs(root, null, null);
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		/*
		 * Roo1-2, Root1-2-1, Root1-2-1-1, Root1-2-2
		 */
		assertEquals(4,  result.size());
	}

	@Test
	public void testGetAffectedItems() throws TestException {
		List<Long> targets = Arrays.asList(new Long[] {
				1l
		});
		
		Map<String, List> result;
		Session session = repository.getSessionFactory().openSession();
		
		try {
			result = repository.getAffectedItems(targets, session, session.getCriteriaBuilder());
		}finally {
			session.close();
		}
		
		assertNotNull(result);
		assertFalse(result.get("users").isEmpty());
		assertFalse(result.get("devices").isEmpty());	
		
		for(User u : (List<User>)result.get("users")) {
			if(!targets.contains(u.getDomain().getSeq())){
				throw new TestException("Invalid result");
			}
		}
		
		for(Device d : (List<Device>)result.get("devices")) {
			if(!targets.contains(d.getDomain().getSeq())){
				throw new TestException("Invalid result");
			}
		}
	}

	@Ignore
	@Test
	public void testAlignAfterMove() {
		fail("moveItems 대체");
	}
	
	@Test
	public void testCalculateStartOrderWhenChild() throws GwanakException {	
		
		HierarchyItem targetItem =new HierarchyItem();
		targetItem.setDepth(1l);
		targetItem.setSeq(6l);
		
		targetItem.setChildOrder(1l);
		targetItem.setRootOrder(2l);		
		targetItem.setHierarchyGroup(new HierarchyGroup("domains"));
		
		Session session = HibernateUtil.getSession();
		
		try {
			long result = repository.calculateStartOrder("child", targetItem, "domains", session);
			assertEquals(2, result);
		}finally {
			session.close();
		}				
	}
	
	@Test
	public void testCalculateStartOrderWhenBefore() throws GwanakException {	
		
		HierarchyItem targetItem =new HierarchyItem();
		targetItem.setDepth(1l);
		targetItem.setSeq(6l);
		
		targetItem.setChildOrder(1l);
		targetItem.setRootOrder(2l);	
		targetItem.setHierarchyGroup(new HierarchyGroup("domains"));
		
		Session session = HibernateUtil.getSession();
		
		try {
			long result = repository.calculateStartOrder("before", targetItem, "domains", session);
			assertEquals(1, result);
		}finally {
			session.close();
		}				
	}
	
	@Test
	public void testCalculateStartOrderWhenAfter() throws GwanakException {	
		
		HierarchyItem targetItem =new HierarchyItem();
		targetItem.setDepth(1l);
		targetItem.setSeq(6l);
		
		targetItem.setChildOrder(1l);
		targetItem.setRootOrder(2l);		
		targetItem.setHierarchyGroup(new HierarchyGroup("domains"));
		
		Session session = HibernateUtil.getSession();
		
		try {
			long result = repository.calculateStartOrder("after", targetItem, "domains", session);
			assertEquals(2, result);
		}finally {
			session.close();
		}				
	}

	@Test
	public void testCheckValidName() {	
		HierarchyItem rootCheck = new HierarchyItem();
		rootCheck.setHierarchyGroup(new HierarchyGroup("domains"));
		rootCheck.setName("Unallocated");
		rootCheck.setDepth(0l);
		
		HierarchyItem childCheck = new HierarchyItem();
		childCheck.setHierarchyGroup(new HierarchyGroup("domains"));
		childCheck.setName("Root1-2-1");
		childCheck.setParent(new HierarchyItem(7l));
		childCheck.setRootOrder(2l);		
		childCheck.setDepth(2l);
		
		Session session = HibernateUtil.getSession();
		
		try {
			assertFalse(repository.checkValidName(rootCheck, session));
			assertFalse(repository.checkValidName(childCheck, session));
			
			childCheck.setSeq(8l);	
			assertTrue(repository.checkValidName(childCheck, session));
		}finally {
			session.close();
		}	      
	}

	@Test
	public void testFindAll() {
		List<HierarchyItem> result = (List<HierarchyItem>) repository.findAll(null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());	
	}

	@Test
	public void testInsertT() {
		HierarchyItem newItem = new HierarchyItem(new HierarchyGroup(1l), "first");	
		HierarchyItem inserted = repository.insert(newItem, null);
		
		assertNotNull(inserted);
	}

	@Test
	public void testUpdateT() throws Exception {
		// update id,
		HierarchyItem updateSrc = new HierarchyItem(new HierarchyGroup(1l));
		updateSrc.setName("Root1");
		updateSrc.setId("newId");
		updateSrc.setSeq(6l);
		updateSrc.setDepth(0l);
		
		HierarchyItem updated = repository.update(updateSrc);
		
		assertNotNull(updated);
		assertEquals(updateSrc.getSeq(), updated.getSeq());
		assertEquals(updateSrc.getDepth(), updated.getDepth());
		assertEquals(updateSrc.getName(), updated.getName());
		assertEquals(updateSrc.getId(), updated.getId());	
	}

	@Test
	public void testDeleteT() throws Exception {
		// Delete Root4
		HierarchyItem delete = new HierarchyItem();
		delete.setSeq(13l);
		
		repository.delete(delete);
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"Root1"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<HierarchyItem> result = repository.findMatched("name", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(HierarchyItem d : result) {
			if(!searchKeyList.contains(d.getName())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		
		String[] searchParameters = new String[]{"1", "2"};
		
		List<String> convertedParams = Arrays.asList(searchParameters);
		
		Map<Object, List<HierarchyItem>> find = repository.findAllByColumnAndParameters("seq", searchParameters);		
		
		Set<Object> keySet = find.keySet();
		
		for(Object o : keySet) {
			if(!convertedParams.contains(String.valueOf(o))){
				throw new TestException(TestException.KEY_NOT_MATCH);
			}
		}		
	}

}
