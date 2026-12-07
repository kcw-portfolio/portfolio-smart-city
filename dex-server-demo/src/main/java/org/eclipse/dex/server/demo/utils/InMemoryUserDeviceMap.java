package org.eclipse.dex.server.demo.utils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.enums.InternalValue;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.DeviceRepository;
import org.eclipse.dex.server.demo.repositories.HierarchyItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InMemoryUserDeviceMap {
	
	private static final Logger LOG = LoggerFactory.getLogger(InMemoryUserDeviceMap.class);
	
	private static final Map<String, Long> epAreaMap = new HashMap<String, Long>();
	private static final Map<Long, String> deviceSeqEndpointMap = new HashMap<Long, String>();
	private static final Map<Long, UserAreaMapInfo> userAreaMap = new HashMap<Long, UserAreaMapInfo>();	
	
	private static final HierarchyItemRepository areaRepository;
	private static DeviceRepository deviceRepository;
	
	static {		
		deviceRepository = RepositoryInterceptor.generateRepository(DeviceRepository.class);
		areaRepository = RepositoryInterceptor.generateRepository(HierarchyItemRepository.class);
	}	
	
	public static boolean isExistUser(Long seq) {	
		return userAreaMap.containsKey(seq);
	}
	
	public static boolean isExistDevice(String ep) {	
		return epAreaMap.containsKey(ep);
	}	

	
	public static void addUser(User user) throws Exception {		
		if(user != null && !isExistUser(user.getSeq())) {		
			userAreaMap.put(user.getSeq(), new UserAreaMapInfo(user.getSeq(), user.getLevel().getId(), user.getDomain().getSeq()));			
		}		
	}
	
	public static void addDevice(String ep) {	
		if(!isExistDevice(ep)) {			
			Device device = deviceRepository.findOneById(ep);
			epAreaMap.put(ep, device.getDomain().getSeq());
			deviceSeqEndpointMap.put(device.getSeq(), ep);
		}		
	}
	
	public static void changeUserAreaAndRight(User changedUser) {
		if(userAreaMap.get(changedUser.getSeq()) != null) {
			Long userSeq = changedUser.getSeq();
			UserLevel level = changedUser.getLevel();
			HierarchyItem area = changedUser.getDomain();
			
			if(level != null) {
				userAreaMap.get(userSeq).setRight(level.getId());
			}
			
			if(area != null) {
				LOG.info("Change User[seq:{}] Area : {} => {}", userSeq, 
						userAreaMap.get(userSeq).getAreaSeq(), area.getSeq());
				userAreaMap.get(userSeq).changeAreas(area.getSeq());				
			}
		}				
	}
	
	public static void changeDeviceAreaByEp(String ep, Long areaSeq) {
		LOG.info("Change Device[{}] Area : {} => {}", ep, epAreaMap.get(ep), areaSeq);
		
		if(areaSeq != null) {
			epAreaMap.put(ep, areaSeq);
		}		
	}
	
	public static void changeDeviceAreaBySeq(Device changedDevice) {
		String ep = deviceSeqEndpointMap.get(changedDevice.getSeq());
		HierarchyItem area = changedDevice.getDomain();
		
		if(ep == null) {
			LOG.error("Endpoint Not found.");
			return;
		}
		
		LOG.info("Change Device[{}] Area : {} => {}", ep, epAreaMap.get(ep), area.getSeq());
		
		if(area != null) {
			epAreaMap.put(ep, area.getSeq());
		}		
	}
	
	public static void changeDeviceAreaBySeq(List<Device> changedDeviceList) {		
		for(Device changedDevice : changedDeviceList) {
			String ep = deviceSeqEndpointMap.get(changedDevice.getSeq());
			HierarchyItem area = changedDevice.getDomain();
			
			if(ep == null) {
				LOG.error("Endpoint Not found.");
				continue;
			}
			
			LOG.info("Change Device[{}] Area : {} => {}", ep, epAreaMap.get(ep), area.getSeq());
			
			if(area != null) {
				epAreaMap.put(ep, area.getSeq());
			}			
		}				
	}
	
	public static boolean isUserDevice(User user, String ep) {		
		if(user == null || user.getLevel().getId() >= InternalValue.FREE_PASS_LEVEL.getValue()) {
			return true;
		}		
		return userAreaMap.get(user.getSeq()).isMine(epAreaMap.get(ep));
	}
	
	static class UserAreaMapInfo{
		Long seq;		
		Long right;
		Long areaSeq;
		Set<Long> areas;
		
		public UserAreaMapInfo(Long seq, Long right, Long areaSeq) throws Exception {
			this.seq = seq;
			this.right = right;
			this.areaSeq = areaSeq;			
			this.areas = new HashSet<>(areaRepository.getAffectedSeqs(areaRepository.findOneBySeq(areaSeq, null), null, null));
		}
		
		public void changeAreas(Long areaSeq) {
			this.areaSeq = areaSeq;
			this.areas = new HashSet<>(areaRepository.getAffectedSeqs(areaRepository.findOneBySeq(areaSeq, null), null, null));
		}	
		
		public boolean isMine(Long areaSeq) {
			//Unallocated Administrator Level User FreePass
			if(this.areaSeq == 1 && right >= InternalValue.ADMINISTRATOR_LEVEL.getValue()) {
				return true;
			}		
			return areas.contains(areaSeq);
		}		
		
		public Long getSeq() {
			return seq;
		}		

		public Long getRight() {
			return right;
		}		
		
		public void setRight(Long right) {
			this.right = right;
		}

		public Long getAreaSeq() {
			return areaSeq;
		}		

		public Set<Long> getAreas() {
			return areas;
		}			
	}
}
