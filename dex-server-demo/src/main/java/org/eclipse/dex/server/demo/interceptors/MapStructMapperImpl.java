package org.eclipse.dex.server.demo.interceptors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Generated;
import org.eclipse.dex.core.Link;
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
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtch;
import org.eclipse.dex.server.demo.smartcity.base.models.Mg;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-05-07T23:16:15+0900",
    comments = "version: 1.4.2.Final, compiler: Eclipse JDT (IDE) 1.4.300.v20221108-0856, environment: Java 17.0.5 (Eclipse Adoptium)"
)
public class MapStructMapperImpl implements MapStructMapper {

    @Override
    public void update(DataRecordCurrentNumber src, DataRecordCurrentNumber dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getEndpoint() != null ) {
            dst.setEndpoint( src.getEndpoint() );
        }
        if ( src.getNode() != null ) {
            dst.setNode( src.getNode() );
        }
        if ( src.getObjectId() != null ) {
            dst.setObjectId( src.getObjectId() );
        }
        if ( src.getObjectInstanceId() != null ) {
            dst.setObjectInstanceId( src.getObjectInstanceId() );
        }
        if ( src.getResourceId() != null ) {
            dst.setResourceId( src.getResourceId() );
        }
        if ( src.getResourceInstanceId() != null ) {
            dst.setResourceInstanceId( src.getResourceInstanceId() );
        }
        if ( src.getUrl() != null ) {
            dst.setUrl( src.getUrl() );
        }
        if ( src.getValue() != null ) {
            dst.setValue( src.getValue() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
    }

    @Override
    public void update(DataRecordCurrentStr src, DataRecordCurrentStr dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getEndpoint() != null ) {
            dst.setEndpoint( src.getEndpoint() );
        }
        if ( src.getNode() != null ) {
            dst.setNode( src.getNode() );
        }
        if ( src.getObjectId() != null ) {
            dst.setObjectId( src.getObjectId() );
        }
        if ( src.getObjectInstanceId() != null ) {
            dst.setObjectInstanceId( src.getObjectInstanceId() );
        }
        if ( src.getResourceId() != null ) {
            dst.setResourceId( src.getResourceId() );
        }
        if ( src.getResourceInstanceId() != null ) {
            dst.setResourceInstanceId( src.getResourceInstanceId() );
        }
        if ( src.getUrl() != null ) {
            dst.setUrl( src.getUrl() );
        }
        if ( src.getValue() != null ) {
            dst.setValue( src.getValue() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
    }

    @Override
    public void update(Device src, Device dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getLatitude() != null ) {
            dst.setLatitude( src.getLatitude() );
        }
        if ( src.getLongitude() != null ) {
            dst.setLongitude( src.getLongitude() );
        }
        Link[] objectLinks = src.getObjectLinks();
        if ( objectLinks != null ) {
            dst.setObjectLinks( Arrays.copyOf( objectLinks, objectLinks.length ) );
        }
        if ( src.getHostAddress() != null ) {
            dst.setHostAddress( src.getHostAddress() );
        }
        if ( src.getPort() != null ) {
            dst.setPort( src.getPort() );
        }
        if ( src.getServerHostAddress() != null ) {
            dst.setServerHostAddress( src.getServerHostAddress() );
        }
        if ( src.getServerPort() != null ) {
            dst.setServerPort( src.getServerPort() );
        }
        if ( src.getLifeTimeInSec() != null ) {
            dst.setLifeTimeInSec( src.getLifeTimeInSec() );
        }
        if ( src.getSmsNumber() != null ) {
            dst.setSmsNumber( src.getSmsNumber() );
        }
        if ( src.getLwM2mVersion() != null ) {
            dst.setLwM2mVersion( src.getLwM2mVersion() );
        }
        if ( src.getBindingMode() != null ) {
            dst.setBindingMode( src.getBindingMode() );
        }
        if ( src.getLinkPayload() != null ) {
            dst.setLinkPayload( src.getLinkPayload() );
        }
        if ( src.getRegistrationDate() != null ) {
            dst.setRegistrationDate( src.getRegistrationDate() );
        }
        if ( src.getRegistrationId() != null ) {
            dst.setRegistrationId( src.getRegistrationId() );
        }
        if ( src.getRootPath() != null ) {
            dst.setRootPath( src.getRootPath() );
        }
        if ( src.getRole() != null ) {
            dst.setRole( src.getRole() );
        }
        if ( src.getRegType() != null ) {
            dst.setRegType( src.getRegType() );
        }
        if ( src.getLastUpdate() != null ) {
            dst.setLastUpdate( src.getLastUpdate() );
        }
        if ( src.getActive() != null ) {
            dst.setActive( src.getActive() );
        }
        if ( src.getEnable() != null ) {
            dst.setEnable( src.getEnable() );
        }
        if ( src.getIsError() != null ) {
            dst.setIsError( src.getIsError() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getStatus() != null ) {
            dst.setStatus( src.getStatus() );
        }
        if ( src.getConnection() != null ) {
            dst.setConnection( src.getConnection() );
        }
        if ( src.getDomain() != null ) {
            if ( dst.getDomain() == null ) {
                dst.setDomain( new HierarchyItem() );
            }
            update( src.getDomain(), dst.getDomain() );
        }
        if ( src.getType() != null ) {
            if ( dst.getType() == null ) {
                dst.setType( new HierarchyItem() );
            }
            update( src.getType(), dst.getType() );
        }
        if ( dst.getExtendValues() != null ) {
            List<DeviceExtendValue> list = ignoreEmptyList( src.getExtendValues() );
            if ( list != null ) {
                dst.getExtendValues().clear();
                dst.getExtendValues().addAll( list );
            }
        }
        else {
            List<DeviceExtendValue> list = ignoreEmptyList( src.getExtendValues() );
            if ( list != null ) {
                dst.setExtendValues( list );
            }
        }
        if ( dst.getValues() != null ) {
            Map<String, String> map = src.getValues();
            if ( map != null ) {
                dst.getValues().clear();
                dst.getValues().putAll( map );
            }
        }
        else {
            Map<String, String> map = src.getValues();
            if ( map != null ) {
                dst.setValues( new HashMap<String, String>( map ) );
            }
        }
        if ( src.getRawPublicKey() != null ) {
            dst.setRawPublicKey( src.getRawPublicKey() );
        }
        if ( src.getIdentity() != null ) {
            dst.setIdentity( src.getIdentity() );
        }
        if ( src.getUseX509Cert() != null ) {
            dst.setUseX509Cert( src.getUseX509Cert() );
        }
    }

    @Override
    public void update(DeviceExtendValue src, DeviceExtendValue dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getEndpoint() != null ) {
            if ( dst.getEndpoint() == null ) {
                dst.setEndpoint( new Device() );
            }
            update( src.getEndpoint(), dst.getEndpoint() );
        }
        if ( src.getLwM2mPath() != null ) {
            dst.setLwM2mPath( src.getLwM2mPath() );
        }
        if ( src.getValue() != null ) {
            dst.setValue( src.getValue() );
        }
        if ( src.getType() != null ) {
            dst.setType( src.getType() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
    }

    @Override
    public void update(Firmware src, Firmware dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getPackageFile() != null ) {
            if ( dst.getPackageFile() == null ) {
                dst.setPackageFile( new IntegratedFile() );
            }
            update( src.getPackageFile(), dst.getPackageFile() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getVersion() != null ) {
            dst.setVersion( src.getVersion() );
        }
    }

    @Override
    public void update(HibSecurity src, HibSecurity dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSecurityId() != null ) {
            dst.setSecurityId( src.getSecurityId() );
        }
        if ( src.getEndpoint() != null ) {
            dst.setEndpoint( src.getEndpoint() );
        }
        if ( src.getModelNumber() != null ) {
            dst.setModelNumber( src.getModelNumber() );
        }
        if ( src.getSerialNumber() != null ) {
            dst.setSerialNumber( src.getSerialNumber() );
        }
        if ( src.getIdentity() != null ) {
            dst.setIdentity( src.getIdentity() );
        }
        byte[] preSharedKey = src.getPreSharedKey();
        if ( preSharedKey != null ) {
            dst.setPreSharedKey( Arrays.copyOf( preSharedKey, preSharedKey.length ) );
        }
        if ( src.getRawPublicKey() != null ) {
            dst.setRawPublicKey( src.getRawPublicKey() );
        }
        dst.setUseX509Cert( src.isUseX509Cert() );
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getSecurityInfo() != null ) {
            dst.setSecurityInfo( src.getSecurityInfo() );
        }
    }

    @Override
    public void update(HierarchyGroup src, HierarchyGroup dst) {
        if ( src == null ) {
            return;
        }

        if ( dst.getItems() != null ) {
            List<HierarchyItem> list = ignoreEmptyList( src.getItems() );
            if ( list != null ) {
                dst.getItems().clear();
                dst.getItems().addAll( list );
            }
        }
        else {
            List<HierarchyItem> list = ignoreEmptyList( src.getItems() );
            if ( list != null ) {
                dst.setItems( list );
            }
        }
        if ( dst.getAllItems() != null ) {
            List<HierarchyItem> list1 = ignoreEmptyList( src.getAllItems() );
            if ( list1 != null ) {
                dst.getAllItems().clear();
                dst.getAllItems().addAll( list1 );
            }
        }
        else {
            List<HierarchyItem> list1 = ignoreEmptyList( src.getAllItems() );
            if ( list1 != null ) {
                dst.setAllItems( list1 );
            }
        }
        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getUnclassified() != null ) {
            if ( dst.getUnclassified() == null ) {
                dst.setUnclassified( new HierarchyItem() );
            }
            update( src.getUnclassified(), dst.getUnclassified() );
        }
        if ( src.getMaxDepth() != null ) {
            dst.setMaxDepth( src.getMaxDepth() );
        }
        if ( src.getSlug() != null ) {
            dst.setSlug( src.getSlug() );
        }
    }

    @Override
    public void update(HierarchyItem src, HierarchyItem dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getHierarchyGroup() != null ) {
            if ( dst.getHierarchyGroup() == null ) {
                dst.setHierarchyGroup( new HierarchyGroup() );
            }
            update( src.getHierarchyGroup(), dst.getHierarchyGroup() );
        }
        if ( src.getParent() != null ) {
            if ( dst.getParent() == null ) {
                dst.setParent( new HierarchyItem() );
            }
            update( src.getParent(), dst.getParent() );
        }
        if ( dst.getChildren() != null ) {
            List<HierarchyItem> list = ignoreEmptyList( src.getChildren() );
            if ( list != null ) {
                dst.getChildren().clear();
                dst.getChildren().addAll( list );
            }
        }
        else {
            List<HierarchyItem> list = ignoreEmptyList( src.getChildren() );
            if ( list != null ) {
                dst.setChildren( list );
            }
        }
        if ( src.getDepth() != null ) {
            dst.setDepth( src.getDepth() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getRootOrder() != null ) {
            dst.setRootOrder( src.getRootOrder() );
        }
        if ( src.getChildOrder() != null ) {
            dst.setChildOrder( src.getChildOrder() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getPosition() != null ) {
            dst.setPosition( src.getPosition() );
        }
        if ( dst.getUsers() != null ) {
            List<User> list1 = ignoreEmptyList( src.getUsers() );
            if ( list1 != null ) {
                dst.getUsers().clear();
                dst.getUsers().addAll( list1 );
            }
        }
        else {
            List<User> list1 = ignoreEmptyList( src.getUsers() );
            if ( list1 != null ) {
                dst.setUsers( list1 );
            }
        }
        if ( dst.getDevices() != null ) {
            List<Device> list2 = ignoreEmptyList( src.getDevices() );
            if ( list2 != null ) {
                dst.getDevices().clear();
                dst.getDevices().addAll( list2 );
            }
        }
        else {
            List<Device> list2 = ignoreEmptyList( src.getDevices() );
            if ( list2 != null ) {
                dst.setDevices( list2 );
            }
        }
        if ( dst.getTypeDevice() != null ) {
            List<Device> list3 = ignoreEmptyList( src.getTypeDevice() );
            if ( list3 != null ) {
                dst.getTypeDevice().clear();
                dst.getTypeDevice().addAll( list3 );
            }
        }
        else {
            List<Device> list3 = ignoreEmptyList( src.getTypeDevice() );
            if ( list3 != null ) {
                dst.setTypeDevice( list3 );
            }
        }
        dst.setMatched( src.isMatched() );
        if ( dst.getItems() != null ) {
            List list4 = src.getItems();
            if ( list4 != null ) {
                dst.getItems().clear();
                dst.getItems().addAll( list4 );
            }
        }
        else {
            List list4 = src.getItems();
            if ( list4 != null ) {
                dst.setItems( new ArrayList( list4 ) );
            }
        }
        if ( dst.getFiles() != null ) {
            Set<IntegratedFile> set = src.getFiles();
            if ( set != null ) {
                dst.getFiles().clear();
                dst.getFiles().addAll( set );
            }
        }
        else {
            Set<IntegratedFile> set = src.getFiles();
            if ( set != null ) {
                dst.setFiles( new HashSet<IntegratedFile>( set ) );
            }
        }
        if ( src.getTel() != null ) {
            dst.setTel( src.getTel() );
        }
        if ( src.getAddress() != null ) {
            dst.setAddress( src.getAddress() );
        }
        if ( src.getIcon() != null ) {
            dst.setIcon( src.getIcon() );
        }
        dst.setChildrenCount( src.getChildrenCount() );
        if ( dst.getTemporaryFileKeys() != null ) {
            dst.getTemporaryFileKeys().clear();
            List<String> list5 = ignoreEmptyList( src.getTemporaryFileKeys() );
            if ( list5 != null ) {
                dst.getTemporaryFileKeys().addAll( list5 );
            }
        }
    }

    @Override
    public void update(HierarchyTitle src, HierarchyTitle dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getGroup() != null ) {
            if ( dst.getGroup() == null ) {
                dst.setGroup( new HierarchyGroup() );
            }
            update( src.getGroup(), dst.getGroup() );
        }
        if ( src.getDepth() != null ) {
            dst.setDepth( src.getDepth() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getIcon() != null ) {
            dst.setIcon( src.getIcon() );
        }
    }

    @Override
    public void update(IntegratedFile src, IntegratedFile dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getFileExt() != null ) {
            dst.setFileExt( src.getFileExt() );
        }
        if ( src.getFileFullPath() != null ) {
            dst.setFileFullPath( src.getFileFullPath() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getMimeType() != null ) {
            dst.setMimeType( src.getMimeType() );
        }
        if ( src.getFileDate() != null ) {
            dst.setFileDate( src.getFileDate() );
        }
        if ( src.getSetKey() != null ) {
            dst.setSetKey( src.getSetKey() );
        }
        if ( src.getParamName() != null ) {
            dst.setParamName( src.getParamName() );
        }
        if ( src.getFileSize() != null ) {
            dst.setFileSize( src.getFileSize() );
        }
        dst.setDownloaded( src.getDownloaded() );
        if ( src.getDomain() != null ) {
            if ( dst.getDomain() == null ) {
                dst.setDomain( new HierarchyItem() );
            }
            update( src.getDomain(), dst.getDomain() );
        }
        if ( src.getFirmware() != null ) {
            if ( dst.getFirmware() == null ) {
                dst.setFirmware( new Firmware() );
            }
            update( src.getFirmware(), dst.getFirmware() );
        }
    }

    @Override
    public void update(ObjectDefinition src, ObjectDefinition dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getVersion() != null ) {
            dst.setVersion( src.getVersion() );
        }
        if ( src.getDescription() != null ) {
            dst.setDescription( src.getDescription() );
        }
        if ( src.getInstancetype() != null ) {
            dst.setInstancetype( src.getInstancetype() );
        }
        if ( src.getMandatory() != null ) {
            dst.setMandatory( src.getMandatory() );
        }
        if ( dst.getResourcedefs() != null ) {
            List<ResourceDefinition> list = ignoreEmptyList( src.getResourcedefs() );
            if ( list != null ) {
                dst.getResourcedefs().clear();
                dst.getResourcedefs().addAll( list );
            }
        }
        else {
            List<ResourceDefinition> list = ignoreEmptyList( src.getResourcedefs() );
            if ( list != null ) {
                dst.setResourcedefs( list );
            }
        }
        if ( src.getResourceCount() != null ) {
            dst.setResourceCount( src.getResourceCount() );
        }
        if ( src.getPermissions() != null ) {
            dst.setPermissions( src.getPermissions() );
        }
        if ( src.getUrn() != null ) {
            dst.setUrn( src.getUrn() );
        }
        if ( src.getLwm2mVersion() != null ) {
            dst.setLwm2mVersion( src.getLwm2mVersion() );
        }
        if ( src.getDescription2() != null ) {
            dst.setDescription2( src.getDescription2() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
    }

    @Override
    public void update(ObjectPermission src, ObjectPermission dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getCreate() != null ) {
            dst.setCreate( src.getCreate() );
        }
        if ( src.getDelete() != null ) {
            dst.setDelete( src.getDelete() );
        }
        if ( src.getRead() != null ) {
            dst.setRead( src.getRead() );
        }
        if ( src.getWrite() != null ) {
            dst.setWrite( src.getWrite() );
        }
        if ( src.getExecute() != null ) {
            dst.setExecute( src.getExecute() );
        }
        if ( src.getObserve() != null ) {
            dst.setObserve( src.getObserve() );
        }
        if ( src.getDiscover() != null ) {
            dst.setDiscover( src.getDiscover() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
    }

    @Override
    public void update(ObservationInfo src, ObservationInfo dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getEndpoint() != null ) {
            dst.setEndpoint( src.getEndpoint() );
        }
        if ( src.getPath() != null ) {
            dst.setPath( src.getPath() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        dst.setObserve( src.isObserve() );
        dst.setWatch( src.isWatch() );
    }

    @Override
    public void update(ResourceDefinition src, ResourceDefinition dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getOperations() != null ) {
            dst.setOperations( src.getOperations() );
        }
        if ( src.getInstanceName() != null ) {
            dst.setInstanceName( src.getInstanceName() );
        }
        if ( src.getInstancetype() != null ) {
            dst.setInstancetype( src.getInstancetype() );
        }
        if ( src.isMandatory() != null ) {
            dst.setMandatory( src.isMandatory() );
        }
        if ( src.getType() != null ) {
            dst.setType( src.getType() );
        }
        if ( src.getResourceRange() != null ) {
            dst.setResourceRange( src.getResourceRange() );
        }
        if ( src.getUnits() != null ) {
            dst.setUnits( src.getUnits() );
        }
        if ( src.getDescription() != null ) {
            dst.setDescription( src.getDescription() );
        }
        if ( src.getObject() != null ) {
            if ( dst.getObject() == null ) {
                dst.setObject( new ObjectDefinition() );
            }
            update( src.getObject(), dst.getObject() );
        }
        if ( src.getPermissions() != null ) {
            dst.setPermissions( src.getPermissions() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
    }

    @Override
    public void update(ResourcePermission src, ResourcePermission dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getObjectAuthId() != null ) {
            dst.setObjectAuthId( src.getObjectAuthId() );
        }
        if ( src.getCreate() != null ) {
            dst.setCreate( src.getCreate() );
        }
        if ( src.getDelete() != null ) {
            dst.setDelete( src.getDelete() );
        }
        if ( src.getRead() != null ) {
            dst.setRead( src.getRead() );
        }
        if ( src.getWrite() != null ) {
            dst.setWrite( src.getWrite() );
        }
        if ( src.getExecute() != null ) {
            dst.setExecute( src.getExecute() );
        }
        if ( src.getObserve() != null ) {
            dst.setObserve( src.getObserve() );
        }
        if ( src.getDiscover() != null ) {
            dst.setDiscover( src.getDiscover() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
    }

    @Override
    public void update(Setting src, Setting dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getClassification() != null ) {
            dst.setClassification( src.getClassification() );
        }
        if ( src.getSetKey() != null ) {
            dst.setSetKey( src.getSetKey() );
        }
        if ( src.getAttribute1() != null ) {
            dst.setAttribute1( src.getAttribute1() );
        }
        if ( src.getAttribute2() != null ) {
            dst.setAttribute2( src.getAttribute2() );
        }
        if ( src.getAttribute3() != null ) {
            dst.setAttribute3( src.getAttribute3() );
        }
        if ( src.getAttribute4() != null ) {
            dst.setAttribute4( src.getAttribute4() );
        }
        if ( src.getAttribute5() != null ) {
            dst.setAttribute5( src.getAttribute5() );
        }
        if ( src.getAttribute6() != null ) {
            dst.setAttribute6( src.getAttribute6() );
        }
        if ( src.getAttribute7() != null ) {
            dst.setAttribute7( src.getAttribute7() );
        }
        if ( src.getAttribute8() != null ) {
            dst.setAttribute8( src.getAttribute8() );
        }
        if ( src.getAttribute9() != null ) {
            dst.setAttribute9( src.getAttribute9() );
        }
        if ( src.getAttribute10() != null ) {
            dst.setAttribute10( src.getAttribute10() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
    }

    @Override
    public void update(TemporaryFile src, TemporaryFile dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getSetKey() != null ) {
            dst.setSetKey( src.getSetKey() );
        }
        if ( src.getParamName() != null ) {
            dst.setParamName( src.getParamName() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getExt() != null ) {
            dst.setExt( src.getExt() );
        }
        if ( src.getFullPath() != null ) {
            dst.setFullPath( src.getFullPath() );
        }
        if ( src.getMimeType() != null ) {
            dst.setMimeType( src.getMimeType() );
        }
        if ( src.getFileDate() != null ) {
            dst.setFileDate( src.getFileDate() );
        }
        if ( src.getSize() != null ) {
            dst.setSize( src.getSize() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
    }

    @Override
    public void update(Tracker src, Tracker dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getResourceCount() != null ) {
            dst.setResourceCount( src.getResourceCount() );
        }
        if ( src.getDataset() != null ) {
            dst.setDataset( src.getDataset() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
    }

    @Override
    public void update(User src, User dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getName_en() != null ) {
            dst.setName_en( src.getName_en() );
        }
        if ( src.getPassword() != null ) {
            dst.setPassword( src.getPassword() );
        }
        if ( src.getPhone() != null ) {
            dst.setPhone( src.getPhone() );
        }
        if ( src.getEmail() != null ) {
            dst.setEmail( src.getEmail() );
        }
        if ( src.getAlias() != null ) {
            dst.setAlias( src.getAlias() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getLevel() != null ) {
            if ( dst.getLevel() == null ) {
                dst.setLevel( new UserLevel() );
            }
            update( src.getLevel(), dst.getLevel() );
        }
        if ( src.getPermission() != null ) {
            dst.setPermission( src.getPermission() );
        }
        String[] permissions = src.getPermissions();
        if ( permissions != null ) {
            dst.setPermissions( Arrays.copyOf( permissions, permissions.length ) );
        }
        if ( dst.getUserRightValues() != null ) {
            List<UserPermissionValue> list = ignoreEmptyList( src.getUserRightValues() );
            if ( list != null ) {
                dst.getUserRightValues().clear();
                dst.getUserRightValues().addAll( list );
            }
        }
        else {
            List<UserPermissionValue> list = ignoreEmptyList( src.getUserRightValues() );
            if ( list != null ) {
                dst.setUserRightValues( list );
            }
        }
        if ( dst.getAuthRightValues() != null ) {
            List<UserPermissionValue> list1 = ignoreEmptyList( src.getAuthRightValues() );
            if ( list1 != null ) {
                dst.getAuthRightValues().clear();
                dst.getAuthRightValues().addAll( list1 );
            }
        }
        else {
            List<UserPermissionValue> list1 = ignoreEmptyList( src.getAuthRightValues() );
            if ( list1 != null ) {
                dst.setAuthRightValues( list1 );
            }
        }
        if ( src.getDomain() != null ) {
            if ( dst.getDomain() == null ) {
                dst.setDomain( new HierarchyItem() );
            }
            update( src.getDomain(), dst.getDomain() );
        }
        if ( dst.getAllowedEvent() != null ) {
            dst.getAllowedEvent().clear();
            Set<String> set = src.getAllowedEvent();
            if ( set != null ) {
                dst.getAllowedEvent().addAll( set );
            }
        }
    }

    @Override
    public void update(UserLevel src, UserLevel dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getName_en() != null ) {
            dst.setName_en( src.getName_en() );
        }
        if ( dst.getUsers() != null ) {
            List<User> list = ignoreEmptyList( src.getUsers() );
            if ( list != null ) {
                dst.getUsers().clear();
                dst.getUsers().addAll( list );
            }
        }
        else {
            List<User> list = ignoreEmptyList( src.getUsers() );
            if ( list != null ) {
                dst.setUsers( list );
            }
        }
        String[] permissions = src.getPermissions();
        if ( permissions != null ) {
            dst.setPermissions( Arrays.copyOf( permissions, permissions.length ) );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getRights() != null ) {
            dst.setRights( src.getRights() );
        }
    }

    @Override
    public void update(UserPermission src, UserPermission dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getId() != null ) {
            dst.setId( src.getId() );
        }
        if ( src.getName() != null ) {
            dst.setName( src.getName() );
        }
        if ( src.getName_en() != null ) {
            dst.setName_en( src.getName_en() );
        }
        if ( src.getScript() != null ) {
            dst.setScript( src.getScript() );
        }
        if ( src.getScript_en() != null ) {
            dst.setScript_en( src.getScript_en() );
        }
        dst.setUseValue( src.isUseValue() );
        if ( src.getChain() != null ) {
            dst.setChain( src.getChain() );
        }
        if ( dst.getAuthRightValues() != null ) {
            List<UserPermissionValue> list = ignoreEmptyList( src.getAuthRightValues() );
            if ( list != null ) {
                dst.getAuthRightValues().clear();
                dst.getAuthRightValues().addAll( list );
            }
        }
        else {
            List<UserPermissionValue> list = ignoreEmptyList( src.getAuthRightValues() );
            if ( list != null ) {
                dst.setAuthRightValues( list );
            }
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( dst.getUserRightValues() != null ) {
            List<UserPermissionValue> list1 = ignoreEmptyList( src.getUserRightValues() );
            if ( list1 != null ) {
                dst.getUserRightValues().clear();
                dst.getUserRightValues().addAll( list1 );
            }
        }
        else {
            List<UserPermissionValue> list1 = ignoreEmptyList( src.getUserRightValues() );
            if ( list1 != null ) {
                dst.setUserRightValues( list1 );
            }
        }
    }

    @Override
    public void update(UserPermissionValue src, UserPermissionValue dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getSeq() != null ) {
            dst.setSeq( src.getSeq() );
        }
        if ( src.getValue() != null ) {
            dst.setValue( src.getValue() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getUser() != null ) {
            if ( dst.getUser() == null ) {
                dst.setUser( new User() );
            }
            update( src.getUser(), dst.getUser() );
        }
        if ( src.getRights() != null ) {
            if ( dst.getRights() == null ) {
                dst.setRights( new UserPermission() );
            }
            update( src.getRights(), dst.getRights() );
        }
    }

    @Override
    public void update(ErEvent erEvent, ErEvent origin) {
        if ( erEvent == null ) {
            return;
        }

        if ( erEvent.getSeq() != null ) {
            origin.setSeq( erEvent.getSeq() );
        }
        if ( erEvent.getEventType() != null ) {
            origin.setEventType( erEvent.getEventType() );
        }
        if ( erEvent.getEventYmdhms() != null ) {
            origin.setEventYmdhms( erEvent.getEventYmdhms() );
        }
        if ( erEvent.getEventStatus() != null ) {
            origin.setEventStatus( erEvent.getEventStatus() );
        }
        if ( erEvent.getUserId() != null ) {
            origin.setUserId( erEvent.getUserId() );
        }
        if ( erEvent.getUserIp() != null ) {
            origin.setUserIp( erEvent.getUserIp() );
        }
        if ( erEvent.getServiceId() != null ) {
            origin.setServiceId( erEvent.getServiceId() );
        }
        if ( erEvent.getContent() != null ) {
            origin.setContent( erEvent.getContent() );
        }
        if ( erEvent.getServiceType() != null ) {
            origin.setServiceType( erEvent.getServiceType() );
        }
        if ( erEvent.getOcNo() != null ) {
            origin.setOcNo( erEvent.getOcNo() );
        }
        if ( erEvent.getNote() != null ) {
            origin.setNote( erEvent.getNote() );
        }
        if ( erEvent.getUseClass() != null ) {
            origin.setUseClass( erEvent.getUseClass() );
        }
        if ( erEvent.getInserted() != null ) {
            origin.setInserted( erEvent.getInserted() );
        }
        if ( erEvent.getInsertedId() != null ) {
            origin.setInsertedId( erEvent.getInsertedId() );
        }
        if ( erEvent.getInsertedIp() != null ) {
            origin.setInsertedIp( erEvent.getInsertedIp() );
        }
        if ( erEvent.getUpdated() != null ) {
            origin.setUpdated( erEvent.getUpdated() );
        }
        if ( erEvent.getUpdatedId() != null ) {
            origin.setUpdatedId( erEvent.getUpdatedId() );
        }
        if ( erEvent.getUpdatedIp() != null ) {
            origin.setUpdatedIp( erEvent.getUpdatedIp() );
        }
        if ( erEvent.getSpreadWhether() != null ) {
            origin.setSpreadWhether( erEvent.getSpreadWhether() );
        }
        if ( erEvent.getSpreadContent() != null ) {
            origin.setSpreadContent( erEvent.getSpreadContent() );
        }
        if ( erEvent.getSpreadInserted() != null ) {
            origin.setSpreadInserted( erEvent.getSpreadInserted() );
        }
        if ( erEvent.getSpreadId() != null ) {
            origin.setSpreadId( erEvent.getSpreadId() );
        }
        if ( erEvent.getSpreadTel() != null ) {
            origin.setSpreadTel( erEvent.getSpreadTel() );
        }
    }

    @Override
    public void update(Es112MtmdaRecept src, Es112MtmdaRecept dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getRetYmdHms1() != null ) {
            dst.setRetYmdHms1( src.getRetYmdHms1() );
        }
        if ( src.getRetYmdHms2() != null ) {
            dst.setRetYmdHms2( src.getRetYmdHms2() );
        }
        if ( src.getReceptId() != null ) {
            dst.setReceptId( src.getReceptId() );
        }
        if ( src.getEvtOcrNo() != null ) {
            dst.setEvtOcrNo( src.getEvtOcrNo() );
        }
        if ( src.getReceptYmd() != null ) {
            dst.setReceptYmd( src.getReceptYmd() );
        }
        if ( src.getMtmdaPrcsTyCd() != null ) {
            dst.setMtmdaPrcsTyCd( src.getMtmdaPrcsTyCd() );
        }
        if ( src.getMtmdaPrcsState() != null ) {
            dst.setMtmdaPrcsState( src.getMtmdaPrcsState() );
        }
        if ( src.getTitle() != null ) {
            dst.setTitle( src.getTitle() );
        }
        if ( src.getImgStartYmdHms() != null ) {
            dst.setImgStartYmdHms( src.getImgStartYmdHms() );
        }
        if ( src.getImgEndYmdHms() != null ) {
            dst.setImgEndYmdHms( src.getImgEndYmdHms() );
        }
        if ( src.getPointX() != null ) {
            dst.setPointX( src.getPointX() );
        }
        if ( src.getPointY() != null ) {
            dst.setPointY( src.getPointY() );
        }
        if ( src.getAdresNm() != null ) {
            dst.setAdresNm( src.getAdresNm() );
        }
        if ( src.getConts() != null ) {
            dst.setConts( src.getConts() );
        }
        if ( src.getReceptPrcsYn() != null ) {
            dst.setReceptPrcsYn( src.getReceptPrcsYn() );
        }
        if ( src.getReceptPrcsYmdHms() != null ) {
            dst.setReceptPrcsYmdHms( src.getReceptPrcsYmdHms() );
        }
        if ( src.getFileIdReturnYmdHms() != null ) {
            dst.setFileIdReturnYmdHms( src.getFileIdReturnYmdHms() );
        }
        if ( src.getRgsDate() != null ) {
            dst.setRgsDate( src.getRgsDate() );
        }
        if ( src.getReceptNm() != null ) {
            dst.setReceptNm( src.getReceptNm() );
        }
        if ( src.getReceptTelno() != null ) {
            dst.setReceptTelno( src.getReceptTelno() );
        }
        if ( src.getRecvNo() != null ) {
            dst.setRecvNo( src.getRecvNo() );
        }
        if ( src.getUpdDate() != null ) {
            dst.setUpdDate( src.getUpdDate() );
        }
        if ( dst.getImageSet() != null ) {
            List<Es112MtmdaReceptAtch> list = ignoreEmptyList( src.getImageSet() );
            if ( list != null ) {
                dst.getImageSet().clear();
                dst.getImageSet().addAll( list );
            }
        }
        else {
            List<Es112MtmdaReceptAtch> list = ignoreEmptyList( src.getImageSet() );
            if ( list != null ) {
                dst.setImageSet( list );
            }
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getInsertedId() != null ) {
            dst.setInsertedId( src.getInsertedId() );
        }
        if ( src.getInsertedIp() != null ) {
            dst.setInsertedIp( src.getInsertedIp() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getUpdatedId() != null ) {
            dst.setUpdatedId( src.getUpdatedId() );
        }
        if ( src.getUpdatedIp() != null ) {
            dst.setUpdatedIp( src.getUpdatedIp() );
        }
    }

    @Override
    public void update(Er112v src, Er112v dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getErId() != null ) {
            dst.setErId( src.getErId() );
        }
        if ( src.getErStatusPrCd() != null ) {
            dst.setErStatusPrCd( src.getErStatusPrCd() );
        }
        if ( src.getErStatusCd() != null ) {
            dst.setErStatusCd( src.getErStatusCd() );
        }
        if ( src.getErCaseNo() != null ) {
            dst.setErCaseNo( src.getErCaseNo() );
        }
        if ( src.getErCaseClass() != null ) {
            dst.setErCaseClass( src.getErCaseClass() );
        }
        if ( src.getErCaseType() != null ) {
            dst.setErCaseType( src.getErCaseType() );
        }
        if ( src.getErLatitude() != null ) {
            dst.setErLatitude( src.getErLatitude() );
        }
        if ( src.getErLongitude() != null ) {
            dst.setErLongitude( src.getErLongitude() );
        }
        if ( src.getErLoc() != null ) {
            dst.setErLoc( src.getErLoc() );
        }
        if ( src.getErLocCd() != null ) {
            dst.setErLocCd( src.getErLocCd() );
        }
        if ( src.getErOcYmdhms() != null ) {
            dst.setErOcYmdhms( src.getErOcYmdhms() );
        }
        if ( src.getErSndId() != null ) {
            dst.setErSndId( src.getErSndId() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getInsertedId() != null ) {
            dst.setInsertedId( src.getInsertedId() );
        }
        if ( src.getInsertedIp() != null ) {
            dst.setInsertedIp( src.getInsertedIp() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getUpdatedId() != null ) {
            dst.setUpdatedId( src.getUpdatedId() );
        }
        if ( src.getUpdatedIp() != null ) {
            dst.setUpdatedIp( src.getUpdatedIp() );
        }
    }

    @Override
    public void update(Er119 src, Er119 dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getErId() != null ) {
            dst.setErId( src.getErId() );
        }
        if ( src.getErSndNo() != null ) {
            dst.setErSndNo( src.getErSndNo() );
        }
        if ( src.getErSndId() != null ) {
            dst.setErSndId( src.getErSndId() );
        }
        if ( src.getErLoginYmdhms() != null ) {
            dst.setErLoginYmdhms( src.getErLoginYmdhms() );
        }
        if ( src.getErNo() != null ) {
            dst.setErNo( src.getErNo() );
        }
        if ( src.getErOcYmdhms() != null ) {
            dst.setErOcYmdhms( src.getErOcYmdhms() );
        }
        if ( src.getErPrYmdhms_1() != null ) {
            dst.setErPrYmdhms_1( src.getErPrYmdhms_1() );
        }
        if ( src.getErPrYmdhms_2() != null ) {
            dst.setErPrYmdhms_2( src.getErPrYmdhms_2() );
        }
        if ( src.getErPrYmdhms_3() != null ) {
            dst.setErPrYmdhms_3( src.getErPrYmdhms_3() );
        }
        if ( src.getErPrYmdhms_4() != null ) {
            dst.setErPrYmdhms_4( src.getErPrYmdhms_4() );
        }
        if ( src.getErStatusPrCd() != null ) {
            dst.setErStatusPrCd( src.getErStatusPrCd() );
        }
        if ( src.getErStatusCd() != null ) {
            dst.setErStatusCd( src.getErStatusCd() );
        }
        if ( src.getErTypeNm() != null ) {
            dst.setErTypeNm( src.getErTypeNm() );
        }
        if ( src.getErTypeDetailNm() != null ) {
            dst.setErTypeDetailNm( src.getErTypeDetailNm() );
        }
        if ( src.getErLatitude() != null ) {
            dst.setErLatitude( src.getErLatitude() );
        }
        if ( src.getErLongitude() != null ) {
            dst.setErLongitude( src.getErLongitude() );
        }
        if ( src.getErLoc() != null ) {
            dst.setErLoc( src.getErLoc() );
        }
        if ( src.getErLocCd() != null ) {
            dst.setErLocCd( src.getErLocCd() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getInsertedId() != null ) {
            dst.setInsertedId( src.getInsertedId() );
        }
        if ( src.getInsertedIp() != null ) {
            dst.setInsertedIp( src.getInsertedIp() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getUpdatedId() != null ) {
            dst.setUpdatedId( src.getUpdatedId() );
        }
        if ( src.getUpdatedIp() != null ) {
            dst.setUpdatedIp( src.getUpdatedIp() );
        }
    }

    @Override
    public void update(Mg src, Mg dst) {
        if ( src == null ) {
            return;
        }

        if ( src.getMgId() != null ) {
            dst.setMgId( src.getMgId() );
        }
        if ( src.getMgLoginYmdhms() != null ) {
            dst.setMgLoginYmdhms( src.getMgLoginYmdhms() );
        }
        if ( src.getMgOcId() != null ) {
            dst.setMgOcId( src.getMgOcId() );
        }
        if ( src.getMgOcYmdhms() != null ) {
            dst.setMgOcYmdhms( src.getMgOcYmdhms() );
        }
        if ( src.getMgStype() != null ) {
            dst.setMgStype( src.getMgStype() );
        }
        if ( src.getMgLatitude() != null ) {
            dst.setMgLatitude( src.getMgLatitude() );
        }
        if ( src.getMgLongitude() != null ) {
            dst.setMgLongitude( src.getMgLongitude() );
        }
        if ( src.getMgLoc() != null ) {
            dst.setMgLoc( src.getMgLoc() );
        }
        if ( src.getMgLocCd() != null ) {
            dst.setMgLocCd( src.getMgLocCd() );
        }
        if ( src.getMgRefId() != null ) {
            dst.setMgRefId( src.getMgRefId() );
        }
        if ( src.getMgName() != null ) {
            dst.setMgName( src.getMgName() );
        }
        if ( src.getMgPhone() != null ) {
            dst.setMgPhone( src.getMgPhone() );
        }
        if ( src.getMgBirth() != null ) {
            dst.setMgBirth( src.getMgBirth() );
        }
        if ( src.getMgGender() != null ) {
            dst.setMgGender( src.getMgGender() );
        }
        if ( src.getMgAddress() != null ) {
            dst.setMgAddress( src.getMgAddress() );
        }
        if ( src.getMgGname() != null ) {
            dst.setMgGname( src.getMgGname() );
        }
        if ( src.getMgGphone() != null ) {
            dst.setMgGphone( src.getMgGphone() );
        }
        if ( src.getMgImg() != null ) {
            dst.setMgImg( src.getMgImg() );
        }
        if ( src.getMgPinfo() != null ) {
            dst.setMgPinfo( src.getMgPinfo() );
        }
        if ( src.getMgEtc() != null ) {
            dst.setMgEtc( src.getMgEtc() );
        }
        if ( src.getMgSndId() != null ) {
            dst.setMgSndId( src.getMgSndId() );
        }
        if ( src.getNote() != null ) {
            dst.setNote( src.getNote() );
        }
        if ( src.getUseClass() != null ) {
            dst.setUseClass( src.getUseClass() );
        }
        if ( src.getInserted() != null ) {
            dst.setInserted( src.getInserted() );
        }
        if ( src.getInsertedId() != null ) {
            dst.setInsertedId( src.getInsertedId() );
        }
        if ( src.getInsertedIp() != null ) {
            dst.setInsertedIp( src.getInsertedIp() );
        }
        if ( src.getUpdated() != null ) {
            dst.setUpdated( src.getUpdated() );
        }
        if ( src.getUpdatedId() != null ) {
            dst.setUpdatedId( src.getUpdatedId() );
        }
        if ( src.getUpdatedIp() != null ) {
            dst.setUpdatedIp( src.getUpdatedIp() );
        }
    }
}
