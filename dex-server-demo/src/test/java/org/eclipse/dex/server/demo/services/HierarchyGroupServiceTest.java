package org.eclipse.dex.server.demo.services;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

import org.eclipse.dex.server.demo.repositories.HierarchyGroupRepository;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HierarchyGroupServiceTest {
	
	private static final Logger LOG = LoggerFactory.getLogger(HierarchyGroupServiceTest.class);
	
	private static HierarchyGroupService service;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		HierarchyGroupRepository mockRepository = mock(HierarchyGroupRepository.class);	
		
		
		
		service = new HierarchyGroupService(mockRepository);
	}

	@AfterClass
	public static void tearDownAfterClass() throws Exception {
	}

	@Before
	public void setUp() throws Exception {
	}

	@After
	public void tearDown() throws Exception {
	}


	@Test
	public void testFindAll() {
		fail("Not yet implemented");
	}

	@Test
	public void testFindOneById() {
		fail("Not yet implemented");
	}

	@Test
	public void testFindOneBySeq() {
		fail("Not yet implemented");
	}

	@Test
	public void testInsert() {
		fail("Not yet implemented");
	}

	@Test
	public void testUpdate() {
		fail("Not yet implemented");
	}

	@Test
	public void testDelete() {
		fail("Not yet implemented");
	}

	@Test
	public void testIsAvailableDepth() {
		fail("Not yet implemented");
	}

	@Test
	public void testFindMatched() {
		fail("Not yet implemented");
	}

}
