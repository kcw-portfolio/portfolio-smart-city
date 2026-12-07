package org.eclipse.dex.server.demo.services;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.enums.RegType;
import org.eclipse.dex.server.demo.repositories.DeviceRepository;
import org.eclipse.dex.server.demo.repositories.DeviceRepositoryTest;
import org.eclipse.dex.server.demo.repositories.HierarchyItemRepository;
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

public class DeviceServiceTest {
	
	private static final Logger LOG = LoggerFactory.getLogger(DeviceServiceTest.class);
	
	private static DeviceService service;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		
		DeviceRepository mockRepository = mock(DeviceRepository.class);	
		
		HierarchyItemRepository itemMockRepository = mock(HierarchyItemRepository.class);	
		
		Device[] mockArray = new Device[] {
				new Device(DeviceRepositoryTest.createSimpleRegistration("device1", "device1_reg"), RegType.WEB),
				new Device(DeviceRepositoryTest.createSimpleRegistration("device2", "device2_reg"), RegType.WEB),
				new Device(DeviceRepositoryTest.createSimpleRegistration("device3", "device3_reg"), RegType.WEB)				
		};
		
		for(int i = 0 ; i < mockArray.length ; i++) {
			mockArray[i].setSeq(i+1l);
		}
				
		List<Device> mockList = Arrays.asList(mockArray);
		
		when(itemMockRepository.findOneByIdOfHierarchyGroupAndName(anyString(), any())).thenReturn(new HierarchyItem(1l));
		
		when(mockRepository.findAll(any())).thenReturn(new ResultDataTable(0,mockList));
		
		
		when(mockRepository.findOneBySeq(anyLong())).thenAnswer(new Answer<Device>() {
            @Override
            public Device answer(InvocationOnMock invocation) throws Throwable {           	
            	return mockArray[0];                
            }
        });
		
		when(mockRepository.findOneById(anyString())).thenAnswer(new Answer<Device>() {
            @Override
            public Device answer(InvocationOnMock invocation) throws Throwable {          
            	Device result = null;
            	String id = invocation.getArgument(0, String.class);
            	
            	for(Device d : mockList) {
            		if(d.getId().equals(id)) {
            			result = d;
            			break;
            		}
            	}
            	
            	return result;                
            }
        });
		
		when(mockRepository.findOneByRegistrationId(anyString())).thenAnswer(new Answer<Device>() {
            @Override
            public Device answer(InvocationOnMock invocation) throws Throwable {          
            	Device result = null;
            	String registrationId = invocation.getArgument(0, String.class);
            	
            	for(Device d : mockList) {
            		if(d.getRegistrationId().equals(registrationId)) {
            			result = d;
            			break;
            		}
            	}
            	
            	return result;                
            }
        });
		
		when(mockRepository.findAllBySeqIn(any())).thenAnswer(new Answer<ResultDataTable>() {
            @Override
            public ResultDataTable answer(InvocationOnMock invocation) throws Throwable {          
            	List<Device> result = new ArrayList<Device>();
            	
            	List<Long> seqs = invocation.getArgument(0, List.class);
            	
            	for(Device d : mockList) {
            		if(seqs.contains(d.getSeq())) {
            			result.add(d);            		
            		}
            	}
            	
            	return new ResultDataTable(0, result);                
            }
        });
		
		when(mockRepository.findAllByIdIn(any())).thenAnswer(new Answer<ResultDataTable>() {
            @Override
            public ResultDataTable answer(InvocationOnMock invocation) throws Throwable {          
            	List<Device> result = new ArrayList<Device>();
            	
            	Set<String> endpoints = invocation.getArgument(0, Set.class);
            	
            	for(Device d : mockList) {
            		if(endpoints.contains(d.getId())) {
            			result.add(d);            		
            		}
            	}
            	
            	return new ResultDataTable(0, result);                  
            }
        });
		
		when(mockRepository.findMatched(eq("id"), any())).thenAnswer(new Answer<List<Device>>() {
            @Override
            public List<Device> answer(InvocationOnMock invocation) throws Throwable {          
            	List<Device> result = new ArrayList<Device>();
            	
            	String[] searchValues = invocation.getArgument(1, String[].class);
            	
            	for(Device d : mockList) {
            		for(String s : searchValues) {
            			if(d.getId().equals(s)) {
            				result.add(d);
            				break;
            			}
            		}
            	}
            	
            	return result;                
            }
        });
		
		when(mockRepository.insert(any())).thenAnswer(new Answer<Device>() {
            @Override
            public Device answer(InvocationOnMock invocation) throws Throwable {        
            	
            	Device result = invocation.getArgument(0, Device.class);            	
            	result.setSeq(1l);            	            	
            	
            	return result;                
            }
        });
		
		when(mockRepository.update(any())).thenAnswer(new Answer<Device>() {
            @Override
            public Device answer(InvocationOnMock invocation) throws Throwable {        
            	
            	Device result = invocation.getArgument(0, Device.class);            	
            	result.setSeq(1l);            	            	
            	
            	return result;                
            }
        });
		
		when(mockRepository.updateList(any())).thenAnswer(new Answer<List<Device>>() {
            @Override
            public List<Device> answer(InvocationOnMock invocation) throws Throwable {        
            	
            	List<Device> result = invocation.getArgument(0, List.class);            	
            	
            	return result;                
            }
        });
		
		service = new DeviceService(mockRepository, itemMockRepository);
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
	public void testFindAll() throws NumberFormatException, Exception {
		List<Device> result = (List<Device>) service.findAll(null).getData();
		assertTrue(result != null && !result.isEmpty());
	}

	@Test
	public void testFindOneByDeviceID() {
		Device result = service.findOneById("device1");
		assertNotNull(result);
		assertEquals("device1", result.getId());
	}

	@Test
	public void testFindOneByDeviceRegistrationId() {
		Device result = service.findOneByDeviceRegistrationId("device1_reg");
		assertNotNull(result);
	}

	@Test
	public void testFindAllBySeqList() {
		List<Long> targets = Arrays.asList(new Long[] {
				1l,2l
		});
		
		List<Device> result = (List<Device>) service.findAllBySeqIn(targets).getData();
		assertTrue(result != null && !result.isEmpty() && result.size() == targets.size());	
	}

	@Test
	public void testFindAllByEndpoints() {
		String[] endpoints = new String[]{
				"device1", "device2", "device3"
		};
		
		Set<String> targets = new HashSet<String>(Arrays.asList(endpoints));
		
		List<Device> result = (List<Device>) service.findAllByIdIn(targets).getData();
		assertTrue(result != null && !result.isEmpty() && result.size() == targets.size());	
	}

	@Test
	public void testFindMatchDevices() throws Exception {
		String[] params = new String[] {
				"device1", "device2"
		};
		
		Map<Object, List<Device>> result = service.findMatchDevices("id", params);
		
		assertNotNull(result);
		assertEquals(params.length, result.keySet().size());
	}

	@Test
	public void testInsert() throws Exception {
		Device newDev = new Device(DeviceRepositoryTest.createSimpleRegistration("insert", "insert_reg"), RegType.WEB);		
		Device inserted = service.insertFromWeb(newDev, null);
		
		assertNotNull(inserted);
		assertNotNull(inserted.getSeq());
	}

	@Test
	public void testUpdate() throws Exception {
		final String UPDATE_REG_ID = "new_reg";
		
		Device update = new Device(DeviceRepositoryTest.createSimpleRegistration("update2", "update2"), RegType.WEB);				
		update.setRegistrationId(UPDATE_REG_ID);
		update.setSeq(3l);
		
		Device updated = service.updateFromWeb(update, null);
		
		assertNotNull(updated);
		assertEquals(update.getSeq(), updated.getSeq());
		assertEquals(update.getId(), updated.getId());
		assertEquals(UPDATE_REG_ID, updated.getRegistrationId());
	}

	@Test
	public void testUpdateList() throws Exception {
		final String UPDATE_REG_ID = "new_reg";
		
		Device update = new Device(DeviceRepositoryTest.createSimpleRegistration("update", "update_reg"), RegType.WEB);				
		update.setRegistrationId(UPDATE_REG_ID);
		
		List<Device> params = Arrays.asList(new Device[] {
				update
		});
		
		List<Device> result = service.updateListFromWeb(params, null);
		
		assertNotNull(result);
		assertTrue(!result.isEmpty());
		
		assertEquals(params.size(), result.size());
	}

	@Test
	public void testDeleteDevices() throws Exception {
		List<Long> targets = Arrays.asList(new Long[] {
			1l,2l,3l	
		});
		
		service.deleteDevices(targets, null);
	}

}
