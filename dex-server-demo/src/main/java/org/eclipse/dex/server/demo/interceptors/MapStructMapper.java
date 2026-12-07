package org.eclipse.dex.server.demo.interceptors;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.DataRecordCurrentNumber;
import org.eclipse.dex.server.demo.db.models.DataRecordCurrentStr;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.DeviceExtendValue;
import org.eclipse.dex.server.demo.db.models.Firmware;
import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.HierarchyTitle;
import org.eclipse.dex.server.demo.db.models.IntegratedFile;
import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.db.models.ObjectPermission;
import org.eclipse.dex.server.demo.db.models.ObservationInfo;
import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.eclipse.dex.server.demo.db.models.ResourcePermission;
import org.eclipse.dex.server.demo.db.models.Setting;
import org.eclipse.dex.server.demo.db.models.TemporaryFile;
import org.eclipse.dex.server.demo.db.models.Tracker;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.db.models.UserPermission;
import org.eclipse.dex.server.demo.db.models.UserPermissionValue;
import org.eclipse.dex.server.demo.smartcity.base.models.Er112v;
import org.eclipse.dex.server.demo.smartcity.base.models.Er119;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaRecept;
import org.eclipse.dex.server.demo.smartcity.base.models.Mg;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.control.NoComplexMapping;
import org.mapstruct.factory.Mappers;

@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE, uses = MapStructMapper.class, mappingControl = NoComplexMapping.class )
public interface MapStructMapper {
	
	MapStructMapper INSTANCE = Mappers.getMapper(MapStructMapper.class);		
	
	void update(DataRecordCurrentNumber src, @MappingTarget DataRecordCurrentNumber dst);	
	
	void update(DataRecordCurrentStr src, @MappingTarget DataRecordCurrentStr dst);	
	
//	@Mapping(source = "domain", target = "domain", mappingControl = NoComplexMapping.class)
	void update(Device src, @MappingTarget Device dst);		

	void update(DeviceExtendValue src, @MappingTarget DeviceExtendValue dst);	
	
	void update(Firmware src, @MappingTarget Firmware dst);	
	
	void update(HibSecurity src, @MappingTarget HibSecurity dst);	
	
	void update(HierarchyGroup src, @MappingTarget HierarchyGroup dst);	
	
//	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
	void update(HierarchyItem src, @MappingTarget HierarchyItem dst);	
	
	void update(HierarchyTitle src, @MappingTarget HierarchyTitle dst);	
	
	void update(IntegratedFile src, @MappingTarget IntegratedFile dst);	
	
	void update(ObjectDefinition src, @MappingTarget ObjectDefinition dst);	
	
	void update(ObjectPermission src, @MappingTarget ObjectPermission dst);	
	
	void update(ObservationInfo src, @MappingTarget ObservationInfo dst);	
	
	void update(ResourceDefinition src, @MappingTarget ResourceDefinition dst);	
	
	void update(ResourcePermission src, @MappingTarget ResourcePermission dst);	
	
	void update(Setting src, @MappingTarget Setting dst);	
	
	void update(TemporaryFile src, @MappingTarget TemporaryFile dst);	
	
	void update(Tracker src, @MappingTarget Tracker dst);	
	
	//내부의 domain, level 바로 dst 것으로 변경
	void update(User src, @MappingTarget User dst);	

	void update(UserLevel src, @MappingTarget UserLevel dst);
	
	void update(UserPermission src, @MappingTarget UserPermission dst);
	
	void update(UserPermissionValue src, @MappingTarget UserPermissionValue dst);	
	
	//event update
	void update(ErEvent erEvent, @MappingTarget ErEvent origin);
	
	void update(Es112MtmdaRecept src, @MappingTarget Es112MtmdaRecept dst);
	void update(Er112v src, @MappingTarget Er112v dst);
	void update(Er119 src, @MappingTarget Er119 dst);
	void update(Mg src, @MappingTarget Mg dst);
	
	public default <T> List<T> ignoreEmptyList(List<T> list) {      
    	if(list == null || list.isEmpty()) {
    		return null;
    	}	    	    	
    	return list;
    }

	
}
