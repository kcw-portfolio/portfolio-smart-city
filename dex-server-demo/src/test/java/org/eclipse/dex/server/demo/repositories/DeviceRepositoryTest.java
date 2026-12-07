package org.eclipse.dex.server.demo.repositories;

import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.dex.core.Link;
import org.eclipse.dex.core.request.BindingMode;
import org.eclipse.dex.core.request.Identity;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.enums.RegType;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.registration.Registration;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeviceRepositoryTest {

	static {
		System.setProperty("logback.configurationFile", "logback-config.xml");		
	}
	
	private static final Logger LOG = LoggerFactory.getLogger(DeviceRepositoryTest.class);	
	
	private static TestContainerUtil testContainerUtil;
	
	private static DeviceRepository repository;	

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		if(AllRepositoryTest.INTEGRATED_MODE) {			
			repository = RepositoryInterceptor.generateRepository(DeviceRepository.class);         
		}else {
			testContainerUtil = new TestContainerUtil(AllRepositoryTest.POSTGRESQL_VERSION,
					AllRepositoryTest.POSTGRESQL_DB_NAME, AllRepositoryTest.POSTGRESQL_USER_NAME, AllRepositoryTest.POSTGRESQL_USER_PASSWORD);
			
			testContainerUtil.start();		
		      		        
			repository = RepositoryInterceptor.generateRepository(DeviceRepository.class, testContainerUtil.getSessionFactory());         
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
		List<Device> result = (List<Device>) repository.findAll(null).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
	}

	@Test
	public void testFindOneByIdString() {
		Device result =  repository.findOneById("by_device_id");
		
		assertNotNull(result);
		assertEquals("by_device_id", result.getId());	
	}

	@Test
	public void testFindOneBySeqLong() {
		Device result =  repository.findOneBySeq(1l);
		
		assertNotNull(result);
		assertEquals(1l, result.getSeq().longValue());	
	}

	@Test
	public void testFindOneByRegistrationId() {
		Device result =  repository.findOneByRegistrationId("reg_test");
		
		assertNotNull(result);
		assertEquals("reg_test", result.getRegistrationId());
	}

	@Test
	public void testDeleteById() {
		repository.deleteById("delete1", null);
	}

	@Test
	public void testDeleteBySeq() {
		repository.deleteBySeq(6l);
	}

	@Test
	public void testFindAllBySeqIn() {
		boolean validate = true;
		
		List<Long> searchSeqs = Arrays.asList(new Long[]{1l,2l});
		List<Device> result = (List<Device>) repository.findAllBySeqIn(searchSeqs).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		assertEquals(searchSeqs.size(), result.size());
		
		for(Device d : result) {
			if(!searchSeqs.contains(d.getSeq())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByIdIn() {
		boolean validate = true;
		
		Set<String> searchEndpoints = new HashSet<String>(Arrays.asList(new String[] {"reg_test", "by_device_id"}));
		List<Device> result = (List<Device>) repository.findAllByIdIn(searchEndpoints).getData();	
		
		assertNotNull(result);
		assertFalse(result.isEmpty());		
		assertEquals(searchEndpoints.size(), result.size());
		
		for(Device d : result) {
			if(!searchEndpoints.contains(d.getId())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByIdOfHierarchyGroupOfDomainAndSeqOfDomainIn() {		
		
		boolean validate = true;
		
		List<Long> searchParameter = Arrays.asList(new Long[] {1l});
		
		ResultDataTable resultTable = repository.findAllByIdOfHierarchyGroupOfDomainAndSeqOfDomainIn("domains", searchParameter, null, null);
		List<Device> result = (List<Device>) resultTable.getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());	
		
		for(Device d : result) {			
			if(!"domains".equals(d.getDomain().getHierarchyGroup().getId())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	
	}

	@Test
	public void testFindAllByIdOfHierarchyGroupOfTypeAndSeqOfTypeIn() {
		
		boolean validate = true;
		List<Long> searchParameter = Arrays.asList(new Long[] {25l});
		
		ResultDataTable resultTable = repository.findAllByIdOfHierarchyGroupOfTypeAndSeqOfTypeIn("lwm2m-device-types", searchParameter, null, null);
		
		List<Device> result = (List<Device>) resultTable.getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());	
		
		for(Device d : result) {			
			if(!"lwm2m-device-types".equals(d.getType().getHierarchyGroup().getId()) || !searchParameter.contains(d.getType().getSeq()) ) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testCountById() {
		Long result = repository.countById("reg_test");
		assertEquals(1l, result.longValue());
	}

	@Test
	public void testFindAllByActive() {
		List<Device> result = (List<Device>) repository.findAllByActive(true).getData();
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		
		assertTrue(result.stream().filter(x -> x.getActive()).collect(Collectors.toList()).size() > 0);
	}

	@Test
	public void testUpdateList() throws Exception {
	
		
		List<Device> updates = (List<Device>) repository.findAllBySeqIn(Arrays.asList(new Long[] {3l, 4l})).getData();
		
		Map<Long, Device> convertedMap = updates.stream().collect(Collectors.toMap(Device::getSeq, x->x));
		
		convertedMap.get(3l).setName("new_update1");
		convertedMap.get(4l).setName("new_update2");		
		
		List<Device> result = repository.updateList(updates);
		
		assertNotNull(result);
		assertFalse(result.isEmpty());
		assertTrue(result.size() == updates.size());			
	
		assertEquals(updates.size(), 
				result.stream().filter(x -> x.getName().equals("new_" + x.getId())).collect(Collectors.toList()).size());
	}

	@Ignore
	@Test
	public void testGetCountByConnectionState() {
		fail("Not yet implemented");	
	}

	@Test
	public void testDeleteBySeqIn() throws Exception {
		List<Long> deleteTargets = Arrays.asList(new Long[] {7l});		
		repository.deleteBySeqIn(deleteTargets, null);
	}

	@Test
	public void testSaveOrUpdate() {
		Device newDev = new Device();
		newDev.update(createSimpleRegistration("saveOrUpdate_test", "saveOrUpdate_test"));
		
		Device result = repository.saveOrUpdate(newDev);
		
		assertNotNull(result);		
	}

	@Test
	public void testChangeToDeactive() {
		Device reg = repository.changeToDeactive("deactive_test");		;
		
		assertNotNull(reg);	
		assertFalse(reg.getActive());
	}

	@Test
	public void testInsert() {
		Device inserted = repository.insert(new Device(createSimpleRegistration("insert", "insert"), RegType.WEB));
		assertNotNull(inserted);
		assertNotNull(inserted.getSeq());
	}

	@Test
	public void testUpdateT() throws Exception {
		final String updateProperty = "newName";
		
		Device update = new Device();		
		
		update.setId("reg_test");
		update.setSeq(1l);	
		update.setLifeTimeInSec(60l);
		update.setName(updateProperty);
		
		Device updated = repository.update(update);
		
		assertNotNull(updated);
		assertEquals(updateProperty, updated.getName());
	}

	@Test
	public void testDelete() throws Exception {	
		
		Device device = new Device();
		
		device.setSeq(9l);
		
		repository.delete(device);
	}

	@Test
	public void testFindMatched() {
		String[] searchKeys = new String[] {"reg_test"};
		List<String> searchKeyList = Arrays.asList(searchKeys);
		
		List<Device> result = repository.findMatched("id", searchKeys);
		
		boolean validate = true;		
		
		assertNotNull(result);
		assertTrue(result.size() != 0);		
		
		for(Device d : result) {
			if(!searchKeyList.contains(d.getId())) {
				validate = false;
				break;
			}
		}
		
		assertTrue(validate);
	}

	@Test
	public void testFindAllByColumnAndParameters() throws Exception {
		Map<Object, List<Device>> find = repository.findAllByColumnAndParameters("seq", new String[]{"1"});
		
		Set<Object> keySet = find.keySet();
		
		assertFalse(keySet.isEmpty());
	}
	
	public static Registration createSimpleRegistration(String ep, String regId) {

		InetAddress local = null;
		
		try {
			local = InetAddress.getLocalHost();
		} catch (UnknownHostException e) {			
			e.printStackTrace();
		}
		
        Registration.Builder builder = new Registration.Builder(regId, ep, Identity.unsecure(local, 9999));

        return builder.lifeTimeInSec(100l).smsNumber("010-1111-1111").bindingMode(BindingMode.U).objectLinks(new Link[] {})
                .build();
    }

}
