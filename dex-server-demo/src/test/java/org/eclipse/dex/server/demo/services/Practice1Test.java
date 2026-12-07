package org.eclipse.dex.server.demo.services;

import static org.junit.Assert.*;

import java.util.Arrays;

import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

@Ignore
public class Practice1Test {
	private static final ObjectDefinitionService service = new ObjectDefinitionService();
	
	private static final Logger LOG = LoggerFactory.getLogger(Practice1Test.class);
	
	private static int createObjectId = 1000000;
	private static int updateObjectId = createObjectId + 1;
	private static int deleteObjectId = createObjectId + 2;
	private static Integer[] deleteObjectIds = {createObjectId + 3, createObjectId + 4};
		
	/*
	 * Before Once
	 */
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {	
		System.setProperty("logback.configurationFile", "logback-config.xml");		
		
		try {
			int[] removes = {createObjectId, updateObjectId, deleteObjectId, deleteObjectIds[0] , deleteObjectIds[1]};
			
//			for(int deleteItem : removes) {
//				if(service.findOneByObjectID(deleteItem) != null) {
//					service.delete(deleteItem);
//				}
//			}			
			
		}catch(Exception e) {
			e.printStackTrace();
		}		
	}

	/*
	 * After Once
	 */
	@AfterClass
	public static void tearDownAfterClass() throws Exception {
		
		try {
			
			int[] removes = {createObjectId, updateObjectId, deleteObjectId, deleteObjectIds[0] , deleteObjectIds[1]};
			
//			for(int deleteItem : removes) {
//				if(service.findOneByObjectID(deleteItem) != null) {
//					service.delete(deleteItem);
//				}
//			}			
			
		}catch(Exception e) {
			e.printStackTrace();
		}		
	}

	/*
	 * Call Before each Method	
	 */
	@Before
	public void setUp() throws Exception {
		
	}

	/*
	 * Call After each Method	
	 */
	@After
	public void tearDown() throws Exception {
		
	}

	@Test
	public void testFindOneByObjectID() {
		assertNotNull(service.findOneByObjectID(0));		
	}
	
	@Test
	public void testFindOneByObjectIDFaill() {
		assertNull(service.findOneByObjectID(992399));		
	}

	@Test
	public void testFindAll() {
		assertNotEquals(0, service.findAll(null).getData().size());	
	}

	@Test
	public void testInsert() {
		ObjectDefinition insert = new ObjectDefinition(createObjectId);		
		assertNotNull(service.insert(insert));	
	}

	@Test
	public void testUpdate() throws Exception {
		ObjectDefinition insert = new ObjectDefinition(updateObjectId);		
		insert = service.insert(insert);
		insert.setName("UpdateTest");
		
		assertEquals("UpdateTest", service.update(insert).getName());		
		
	}

	@Test
	public void testDeleteObjects() throws Exception {
		
		
		for(int id : deleteObjectIds) {		
			service.insert(new ObjectDefinition(id));
		}
		
		service.deleteObjects(Arrays.asList(deleteObjectIds));
	}

	@Test
	public void testReQueryObjectModel() {
		fail("Not yet implemented"); // TODO
	}

}
