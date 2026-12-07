package org.eclipse.dex.server.demo.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.auto.ObservationInfoManager;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.Setting;
import org.eclipse.dex.server.demo.enums.RegType;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.DeviceExtendValueRepository;
import org.eclipse.dex.server.demo.repositories.DeviceRepository;
import org.eclipse.dex.server.demo.repositories.HierarchyItemRepository;
import org.eclipse.dex.server.demo.repositories.ObservationInfoRepository;
import org.eclipse.dex.server.demo.utils.InMemoryUserDeviceMap;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.Lwm2mUtils;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.eclipse.dex.server.registration.Registration;
import org.eclipse.dex.server.registration.RegistrationServiceImpl;
import org.hibernate.Session;
import org.modeshape.common.text.Inflector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeviceService {

	private static final Logger LOG = LoggerFactory.getLogger(DeviceService.class);
	
	private DeviceRepository repository = null;	
	
	private HierarchyItemService hService = new HierarchyItemService();
	
	public CommonService commonService = new CommonService();
	
	private ObservationInfoRepository observationInfoRepository =  RepositoryInterceptor.generateRepository(ObservationInfoRepository.class);
	
	private HierarchyItemRepository itemRepository = RepositoryInterceptor.generateRepository(HierarchyItemRepository.class);
	
	private DeviceExtendValueRepository extendValudRepository = RepositoryInterceptor.generateRepository(DeviceExtendValueRepository.class);
	
	private DexServer server;
	
	public final Inflector inflector  = new Inflector();
	
	public DeviceService(){
		repository = RepositoryInterceptor.generateRepository(DeviceRepository.class);
	}
	
	public DeviceService(DeviceRepository repository){
		this.repository = repository;
	}
	
	public DeviceService(DeviceRepository repository, HierarchyItemRepository itemRepository){
		this.repository = repository;
		this.itemRepository = itemRepository;
	}
	
	public DeviceService(DexServer server){
		this.server = server;
		this.repository = RepositoryInterceptor.generateRepository(DeviceRepository.class);			
	}	
	
	public ResultDataTable findAll(SearchParam searchParam) {				
		return repository.findAll(searchParam);
	}
	
	public Device findOneById(String id) {		
		
		if (id == null || "".equals(id)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		return repository.findOneById(id);
	}
	
	public Device findOneBySeq(Long seq) {				
		return repository.findOneBySeq(seq);
	}
	
	public ResultDataTable findAllByDomain(String groupId, String param, SearchParam searchParam, LoginInfo loginInfo) {		
		List<Long> affectedSeqs;
		ResultDataTable result = null;
		
		String column = getFieldNameFromGroupId(groupId);
		
		try {
			if(StringUtils.isNumeric(param)) {
				affectedSeqs = hService.getAllSeqs(Long.parseLong(param), null);
			}else {
				affectedSeqs = hService.getAllSeqsById(groupId, param, null);	
			}
			
			switch(column) {
			case "type":			
				result = repository.findAllByIdOfHierarchyGroupOfTypeAndSeqOfTypeIn(groupId, affectedSeqs, searchParam, loginInfo);
				break;
			default:			
				result = repository.findAllByIdOfHierarchyGroupOfDomainAndSeqOfDomainIn(groupId, affectedSeqs, searchParam, loginInfo);
				break;
			}	
		}catch(Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}	
		
		return result;
	}
	
	public Device findOneByDeviceRegistrationId(String registrationId) {
		return repository.findOneByRegistrationId(registrationId);
	}	
	
	public Registration getRegistrationByRegId(String registrationId) {
		Device find = repository.findOneByRegistrationIdAndActive(registrationId, true);
		Registration result = null;
		
		if(find != null) {
			result = find.getRegistration();
		}
		
		return result;
	}
	
	public Registration getRegistrationByEndpoint(String endpoint) {
		Device find = repository.findOneByIdAndActive(endpoint, true);
		Registration result = null;
		
		if(find != null) {
			result = find.getRegistration();
		}
		
		return result;
	}
	
	public Registration getRegistrationByHostAddress(String hostAddress) {
		Device find = repository.findOneByHostAddressAndActive(hostAddress, true);
		Registration result = null;
		
		if(find != null) {
			result = find.getRegistration();
		}
		
		return result;
	}
	
	public ResultDataTable findAllBySeqIn(List<Long> seqList) {
		return repository.findAllBySeqIn(seqList);

	}
	
	public ResultDataTable findAllByIdIn(Set<String> endpoints) {
		return repository.findAllByIdIn(endpoints);
	}
	
	public Map<Object, List<Device>> findMatchDevices(String column, String[] parameters) {			
		return repository.findAllByColumnAndParameters(column, parameters);	
	}
	
	public Long getDeviceCount(Long seq, String id) {
		return repository.countById(id);
	}
	
	public Device insertFromWeb(Device newDevice, LoginInfo loginInfo) {	  	
		Device rtnDevice = null;	
		
		if (newDevice == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		if (newDevice.getId() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Id"));
		}	
		
		newDevice.setRegType(RegType.WEB);	
		
		if(newDevice.getDomain() == null) {
			Long defaultSeq = itemRepository.findOneByIdOfHierarchyGroupAndName("domains", "Unallocated").getSeq();
			
			if(defaultSeq != null) {
				newDevice.setDomain(new HierarchyItem(defaultSeq));
			}				
		}
		
		if(newDevice.getType() == null) {
			Long defaultTypeSeq = itemRepository.findOneByIdOfHierarchyGroupAndName("lwm2m-device-types", "Unallocated").getSeq();
			
			if(defaultTypeSeq != null) {
				newDevice.setType(new HierarchyItem(defaultTypeSeq));
			}			
		}
		
		if(loginInfo != null && !loginInfo.isFreePassUser()) {
			List<Long> areaSeqList = hService.getAllSeqs(loginInfo.getUserDomainSeq(), null);
			
			if(newDevice.getDomain().getSeq() != null) {
				if(!areaSeqList.contains(newDevice.getDomain().getSeq())) {
					throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
				}	
			}	
			
			// 동일한 id 있는지 체크 후 있으면 등록 불가
			if (getDeviceCount(null, newDevice.getId()) > 0) {
				throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER);						
			}
		}				
		
		rtnDevice = repository.insert(newDevice);			
	    
	    return rtnDevice;
	}
	
	public Device updateFromWeb(Device updateDevice, LoginInfo loginInfo) {	    
		
		Device rtnDevice, originDevice = null;
		
		if(updateDevice == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		if(updateDevice.getSeq() == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Seq"));
		}
		
		originDevice = findOneBySeq(updateDevice.getSeq());	
		
		if(originDevice == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}
		
		if (loginInfo != null && !loginInfo.isFreePassUser()) {
			List<Long> areaSeqList = hService.getAllSeqs(loginInfo.getUserDomainSeq(), null);					
			
			if(!areaSeqList.contains(originDevice.getDomain().getSeq())) {
				throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);							
			}																
		}
		
		// 동일한 id 있는지 체크 후 있으면 등록 불가
		if (updateDevice.getId() != null) {						
			if(!originDevice.getId().equals(updateDevice.getId()) && getDeviceCount(null, updateDevice.getId()) > 0){
				throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Id"));			
			}						
		}				
		
		Device origin = repository.findOneBySeq(updateDevice.getSeq());	
		
		if(updateDevice.getId() != null && !origin.getId().equals(updateDevice.getId()) && origin.getRegType() != RegType.WEB) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_INVALID_PARAMETER);
		}						
		
		updateDevice.setUpdated(new Date());				

		MapStructMapper.INSTANCE.update(updateDevice, origin);		
		
		rtnDevice = repository.update(origin);			
		
		InMemoryUserDeviceMap.changeDeviceAreaBySeq(rtnDevice);				
		
		if(rtnDevice.getLifeTimeInSec() != null && rtnDevice.getLifeTimeInSec() != origin.getLifeTimeInSec()) {
			Lwm2mUtils.write(server, rtnDevice.getId(), rtnDevice.getLifeTimeInSec(), "1/0/1");			
		}								
		
	    return rtnDevice;
	}    
	
    public List<Device> updateListFromWeb(List<Device> updateList, LoginInfo loginInfo) {
        
        List<Device> result, beforeUpdate, exists;            
        Map<Long, Device> convertedMap = new HashMap<>();
        Date current = new Date();        
        
        if(updateList == null || updateList.isEmpty()) {
            throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
        }

        exists = (List<Device>) repository.findAllBySeqIn(
                updateList.stream().map(x -> x.getSeq()).collect(Collectors.toList())).getData();
        
        if(exists == null || exists.isEmpty() || exists.size() != updateList.size()) {
            throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
        }
        
        if (loginInfo != null && !loginInfo.isFreePassUser()) {
        	List<Long> userAreaSeqs = hService.getAllSeqs(loginInfo.getUserDomainSeq(), null);
			for(Device device : exists) {											
				if(!userAreaSeqs.contains(device.getDomain().getSeq())) {
					throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);								
				}						
			}					
		}					
		
		for(Device updateDevice : updateList) {					
			
			Device originDevice = null;
			
			if(updateDevice.getSeq() == null || updateDevice.getId() == null) {
				throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Seq | Id"));
			}
			
			for(Device origin : exists) {
				if(origin.getSeq() == updateDevice.getSeq()){
					originDevice = origin;
					break;
				}											
			}						
			
			if (updateDevice.getId() != null) {												
				if(!originDevice.getId().equals(updateDevice.getId()) && getDeviceCount(null, updateDevice.getId()) > 0){
					throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Id"));			
				}						
			}
		}                
        
        beforeUpdate = new ArrayList<>();
        
        convertedMap = exists.stream().collect(Collectors.toMap(Device::getSeq, x -> x));        
        
        for(Device p : updateList) {
            p.setUpdated(current);
            
            MapStructMapper.INSTANCE.update(p, convertedMap.get(p.getSeq()));        
            beforeUpdate.add(convertedMap.get(p.getSeq()));         
        }
        
        try {
			result = repository.updateList(beforeUpdate);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}
        
        InMemoryUserDeviceMap.changeDeviceAreaBySeq(exists);		
        
        return result;
    }
	
	//Multi Delete Device
	public void deleteDevices(List<Long> deviceSeqList, LoginInfo loginInfo) {	    	
		List<Device> fromDB = (List<Device>) findAllBySeqIn(deviceSeqList).getData();
		
		if(deviceSeqList.size() != fromDB.size()) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);		
		}
		
		List<Long> areaSeqList = hService.getAllSeqs(loginInfo.getUserDomainSeq(), null);
		
		if (loginInfo != null && !loginInfo.isFreePassUser()) {	
			for(Device device : fromDB) {											
				if(!areaSeqList.contains(device.getDomain().getSeq())) {
					throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);										
				}						
			}										
		}						
			
		Session session = repository.getSessionFactory().openSession();		
		session.beginTransaction();
		
		try {										
			List<Device> deviceList = (List<Device>) repository.findAllBySeqIn(deviceSeqList, session).getData();
			List<String> endpoints = deviceList.stream().map(x -> x.getId()).collect(Collectors.toList());
			
			for(Device d : deviceList) {

				ObservationInfoManager.removeByEndpoint(d.getId());
				((RegistrationServiceImpl) server.getRegistrationService()).getStore().removeRegistration(d.getRegistrationId());
			}	
			
			extendValudRepository.deleteBySeqOfEndpointIn(deviceSeqList, session);
			repository.deleteBySeqIn(deviceSeqList, session);
			observationInfoRepository.deleteByEndpointIn(endpoints, session);							
			
			session.getTransaction().commit();
		
		} catch (Exception e) {
			session.getTransaction().rollback();
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		} finally {
			session.close();
		}		
				   		  
	}
	
	private String getFieldNameFromGroupId(String hierarchyGroupId) {
		String[] splitedHierarchyGroupId = hierarchyGroupId != null ? hierarchyGroupId.split("-") : new String[] {"domains"};
		int lastIndex = splitedHierarchyGroupId.length - 1;
		return splitedHierarchyGroupId[lastIndex].substring(0, splitedHierarchyGroupId[lastIndex].length() -1);
	}	
	
	public Map<String, Long> getCountByConnectionState(Map<Long, String> hierarchyItemSeq, Session existSession) {		
		Map<Long, List<Long>> affectedMap = new HashMap<Long, List<Long>>();
		
		for(Long l : hierarchyItemSeq.keySet()) {
			affectedMap.put(l, itemRepository.getAffectedSeqs(itemRepository.findOneBySeq(l, existSession), existSession, null));
		}		
		
		return repository.getCountByConnectionState(hierarchyItemSeq, affectedMap, existSession);		
	}
	
	public Map<String, Object> saveOrUpdate(Registration registration) {			
			
		Device previousDevice = findOneById(registration.getEndpoint());
		Registration prevRegistration = null;

		Map<String, Object> result = new HashMap<String, Object>();
		
		if(previousDevice == null) {
			
			Setting setting = commonService.findOneByClassificationAndKey("LWM2M","autoreg");
			
			if(Boolean.parseBoolean(setting.getAttribute1()) == true) {
				Long defaultSeq = hService.findDefault();
 		    	Long typeDefaultSeq = hService.findTypeDefault();
 		    	
 				previousDevice = new Device(registration, RegType.REGISTRATION); 	 			
 				
 				if(defaultSeq != null) {
 					previousDevice.setDomain(new HierarchyItem(defaultSeq));
				}
				
				if(typeDefaultSeq != null) {
					previousDevice.setType(new HierarchyItem(typeDefaultSeq));
				}
			}else {
				LOG.error("Reject.");
			} 					 				
		}else { 		
			prevRegistration = previousDevice.getRegistration();
			previousDevice.update(registration);
		}
		
		Device repositoryResult = repository.saveOrUpdate(previousDevice);
		
		result.put("result", repositoryResult != null);
		result.put("previous", prevRegistration);	
		
		if(repositoryResult != null) {
			result.put("saved", repositoryResult);
		}		
			
		return result;
	}
	
	public Registration changeToDeactiveByRegId(String registrationId) {
		Device updated = repository.changeToDeactive(registrationId);
		Registration result = null;
		
		if(updated != null) {
			result = updated.getRegistration();			
		}
		
		return result;
	}
	
	public List<Registration> findAllActiveDevicRegistrations(){
		List<Device> dbResult = (List<Device>) repository.findAllByActive(true).getData();
		List<Registration> result = dbResult.stream().map(x -> x.getRegistration()).collect(Collectors.toList());
	
		return result;
	}

}
