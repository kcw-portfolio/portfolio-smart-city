package org.eclipse.dex.server.demo.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.eclipse.dex.server.demo.db.models.Setting;
import org.eclipse.dex.server.demo.repositories.CommonRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CommonServiceTest {
	
	private static final Logger LOG = LoggerFactory.getLogger(CommonServiceTest.class);
	
	private static CommonService service;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		
		CommonRepository mockRepository = mock(CommonRepository.class);	
		
		when(mockRepository.findAll(null))
		.thenReturn(
				new ResultDataTable(0, Arrays.asList(new Setting[] {
						new Setting("test", "testkey", null, null, null, null, null, null, null, null, null, null, null),
						new Setting("SEARCH", "searchkey", null, null, null, null, null, null, null, null, null, null, null)
						})
				));			
		
		when(mockRepository.findAllByClassification(anyString())).thenAnswer(new Answer<ResultDataTable>() {
            @Override
            public ResultDataTable answer(InvocationOnMock invocation) throws Throwable {    
            	ResultDataTable result;
            	
            	List<Setting> find = new ArrayList<Setting>();
            	String classification = invocation.getArgument(0, String.class);
            	
            	for(Setting st : (List<Setting>)mockRepository.findAll(null).getData()) {
            		if(st.getClassification().equals(classification)) {
            			find.add(st);
            		}
            	}
            	
            	return new ResultDataTable(0, find);                
            }
        });
		
		when(mockRepository.findOneByClassificationAndKey(anyString(), anyString())).thenAnswer(new Answer<Setting>() {
            @Override
            public Setting answer(InvocationOnMock invocation) throws Throwable {          
            	Setting result = null;
            	String classification = invocation.getArgument(0, String.class);
            	String key = invocation.getArgument(1, String.class);
            	
            	for(Setting st : (List<Setting>)mockRepository.findAll(null).getData()) {
            		if(st.getClassification().equals(classification) && st.getSetKey().equals(key)) {
            			result = st;
            			break;
            		}
            	}            	
            	return result;                
            }
        });
		
		Setting findOneMock = new Setting("FIRST", "firstkey", null, null, null, null, null, null, null, null, null, null, null);
		findOneMock.setSeq((long) 1);
		
		when(mockRepository.findOneBySeq(1)).thenReturn(findOneMock);
		
		when(mockRepository.insert(any())).thenAnswer(new Answer<Setting>() {
            @Override
            public Setting answer(InvocationOnMock invocation) throws Throwable {          
            	Setting result = null;
            	
            	Setting insert = invocation.getArgument(0, Setting.class);
            	
            	insert.setSeq(1l);    
            	
            	result = insert;
            	  	
            	return result;                
            }
        });
		
		when(mockRepository.update(any())).thenAnswer(new Answer<Setting>() {
            @Override
            public Setting answer(InvocationOnMock invocation) throws Throwable {                      	  	
            	return invocation.getArgument(0, Setting.class);                
            }
        });	

		
//		Mockito.doNothing().when(mockRepository).deleteSetting(anyLong());
		
		service = new CommonService(mockRepository);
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
	public void testFindSettingAll() {
		ResultDataTable result = service.findAll();
		
		assertNotNull(result);
		assertEquals(0, result.getTotal());		
		assertFalse(result.getData().isEmpty());
	}

	@Test
	public void testFindAllByClassification() {
		
		List<Setting> result = (List<Setting>) service.findAllByClassification("test").getData();
		boolean validate = true;
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		for(Setting s : result) {
			if(!s.getClassification().equals("test")) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindOneByClassificationAndKey() {
		Setting find = service.findOneByClassificationAndKey("test", "testkey");
		
		assertEquals("test", find.getClassification());
		assertEquals("testkey", find.getSetKey());		
	}

	@Test
	public void testFindOneBySeq() {
		assertEquals(1l, service.findOneBySeq(1l).getSeq().longValue());
	}

	@Test
	public void testInsert() {
//		Setting inserted = service.insert(new Setting("INSERT", "insertkey", null, null, null, null, null, null, null, null, null, null, null));
//		assertNotNull(inserted);
//		assertNotNull(inserted.getSeq());
	}

	@Test
	public void testUpdate() throws Exception {
		Setting newItem = new Setting("UPDATe", "updatekey", null, null, null, null, null, null, null, null, null, null, null);
		newItem.setSeq(1l);
		
		Setting updated = service.update(newItem);
		assertNotNull(updated);
		assertEquals(newItem.getSeq(), updated.getSeq());
	}

	@Test
	public void testDeleteBySeq() {
		service.deleteBySeq(1);
	}

	@Test
	public void testDeleteSettingByClassification() {
		service.deleteByClassification("Dfdf");
	}

	@Test
	public void testDeleteByClassificationAndKey() {
		service.deleteByClassificationAndKey("test", "key");
	}

}
