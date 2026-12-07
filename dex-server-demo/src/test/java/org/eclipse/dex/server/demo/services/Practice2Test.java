package org.eclipse.dex.server.demo.services;

import static org.junit.Assert.*;

import java.util.Arrays;

import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

@Ignore
public class Practice2Test {
	private static final ResourceDefinitionService service = new ResourceDefinitionService();
	
	private static final int insertObjectId = 10000000;
	private static final int insertResourceId = insertObjectId;
	
	private static final int updateObjectId = insertObjectId + 1;
	private static final int updateResourceId = updateObjectId;
	
	private static final int deleteObjectId = insertObjectId + 2;
	private static final int deleteResourceId = deleteObjectId;
	
	private static final int deleteResourceId2 = deleteObjectId + 1;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("logback.configurationFile", "logback-config.xml");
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
		
	}

	@Test
	public void testFindResoucesByObjectID() {		
		assertNotNull(service.findAll(deleteObjectId, null));
	}
	
	@Test
	public void testFindResoucesByObjectIDFail() {		
		assertNull(service.findAll(1231232, null));
	}

	@Test
	public void testFindOneByObjectIdAndResourceId() {				
		assertNotNull(service.findOneByObjectIdAndResourceId(0, 1));
	}
	
	@Test
	public void testFindOneByObjectIdAndResourceIdFail() {				
		assertNull(service.findOneByObjectIdAndResourceId(123123, 435453));
	}	

	@Test
	public void testInsert() {		
//		assertNotNull(service.insert(new ResourceDefinition(insertObjectId, insertResourceId, null, null, null, null, null, null, null, null, null, null)));
	}

	@Test
	public void testUpdate() throws Exception {
//		ResourceDefinition inserted = service.insert(new ResourceDefinition(updateObjectId, updateResourceId, null, null, null, null, null, null, null, null, null, null));		
//		assertNotNull(service.update(inserted));		
	}
	
	@Test
	public void testDeleteResources() throws Exception {		
		service.deleteResources(deleteObjectId, Arrays.asList(new Integer[] {1}));
	}

	@Test
	public void testReQueryObjectModel() {
		fail("Not yet implemented"); // TODO
	}

}
