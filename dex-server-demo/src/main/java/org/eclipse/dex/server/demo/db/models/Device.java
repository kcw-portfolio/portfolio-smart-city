package org.eclipse.dex.server.demo.db.models;

import java.io.Serializable;
import java.net.InetSocketAddress;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.core.Link;
import org.eclipse.dex.core.request.BindingMode;
import org.eclipse.dex.core.request.Identity;
import org.eclipse.dex.server.demo.enums.RegType;
import org.eclipse.dex.server.demo.utils.JsonFormatUtil;
import org.eclipse.dex.server.registration.Registration;
import org.hibernate.annotations.Formula;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name="lwm2m_device")
public class Device implements Comparable<Device>, Serializable{
	
	//기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,id,name,type,eqType,slaveNo,connection,latitude,longitude,hostAddress"
			+ ",port,serverHostAddress,serverPort,lifeTimeInSec,lwM2mVersion,bindingMode,objectLinks"
			+ ",linkPayload,registrationDate,registrationId,resource4_0_4,rootPath,role,lastUpdate,active"
			+ ",manufacturer"
			+ ",modelNumber,serialNumber,firmwareVersion,macAddress,note,useClass,inserted,updated"
			+ ",x,y,domain[seq,name,parent,arrange,id],values";
		
	@Id
//    @SequenceGenerator(name = "device_seq", sequenceName = "device_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "device_seq") 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;
		
	@Column(length=100, unique = true)
	private String id;
	
	@Column(length=100)
	private String name;
		
	//프로토콜종류-TCP/UDP
	@Column(length=30)
	private String connection;
	
	@Column(length=30)
	private String latitude;
	
	@Column(length=30)
	private String longitude;
	
	@Column(length=100)
	private String hostAddress;
	
    private Integer port;
    
	@Column(length=100)
	private String serverHostAddress;
	
	private Integer serverPort;
	
	@Column(nullable = false)
    private Long lifeTimeInSec;

	@Column(length=20)
    private String smsNumber;

	@Column(length=10)
    private String lwM2mVersion;

	@Column(length=10)
    private BindingMode bindingMode;

	@Transient
    private Link[] objectLinks;
	
	@Column(columnDefinition="TEXT")
	private String linkPayload;

    private Date registrationDate;
	
	@Column(length=200)
    private String registrationId;
	
	@Column(length=50)
    private String rootPath;
	
	
	@Column(length=50)
    private String role;
	
	@Enumerated(EnumType.STRING)
    private RegType regType;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date lastUpdate;

    @Column(nullable = true, columnDefinition = "boolean default false")
    private Boolean active;
        
    @Column(nullable = true, columnDefinition = "boolean default true")
    private Boolean enable;

    @Column(nullable = true, columnDefinition = "boolean default false")
    private Boolean isError;
    
	@Formula("case when enable = false then 'etc' when active is null or active = false then 'offline' when isError = true then 'error' else 'normal' end")
    private String status;	

	private String note;
	
	@Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;	
	
//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;	

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;    
   
	@JsonIgnoreProperties({"hierarchyGroup","depth","children","rootOrder","childOrder","users","devices", "typeDevices", "files", "storeSimulations", "storePCs", "items", "updated", "inserted"})  
    @ManyToOne(fetch = FetchType.EAGER)
   	@JoinColumns({
   		@JoinColumn(name = "hierarchy_item_seq", nullable = true, referencedColumnName="seq")
   	})
   	private HierarchyItem domain;
	
	@JsonIgnoreProperties({"hierarchyGroup","depth","children","rootOrder","childOrder","users","devices", "typeDevices", "files", "storeSimulations", "storePCs", "items", "updated", "inserted"})  
    @ManyToOne(fetch = FetchType.EAGER)
   	@JoinColumns({
   		@JoinColumn(name = "type_seq", nullable = true, referencedColumnName="seq")
   	})
   	private HierarchyItem type;	
	
	@JsonIgnore
	@OneToMany(mappedBy="endpoint", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)	
//	@MapKey(name = "lwM2mPath")
	private List<DeviceExtendValue> extendValues = new ArrayList<DeviceExtendValue>();		
	
	@JsonInclude(Include.NON_EMPTY)
	@JsonProperty
	@Transient
	private Map<String,String> values;
	
	@Formula("(select h.rawPublicKey from lwm2m_security h where h.endpoint = id)")
 	private PublicKey rawPublicKey;
	
	@Formula("(select h.identity from lwm2m_security h where h.endpoint = id)")
	private String identity;
	
	@Formula("(select h.useX509Cert from lwm2m_security h where h.endpoint = id)")
	private Boolean useX509Cert;
	
	public Device() {
		
	}
	
	public Device(Registration registration, RegType regType) {
		this.registrationDate = registration.getRegistrationDate();
    	this.bindingMode = registration.getBindingMode();
    	this.hostAddress = registration.getAddress().getHostAddress();
    	this.active = registration.isAlive();
    	this.lastUpdate = registration.getLastUpdate();
    	this.lifeTimeInSec = registration.getLifeTimeInSec();
    	this.linkPayload = Link.serialize(registration.getObjectLinks());
    	this.lwM2mVersion = registration.getLwM2mVersion();
    	this.objectLinks = registration.getObjectLinks();
    	this.port = registration.getPort();
    	this.registrationId = registration.getId();
    	this.rootPath = registration.getRootPath();    	
    	this.smsNumber = registration.getSmsNumber();
    	this.updated = new Date();
    	this.useClass = 1;
    	this.regType = regType;
    	this.id = registration.getEndpoint();
    	this.name = registration.getEndpoint();
	}

	public Device(
			String deviceID,String deviceName, Float x, Float y) {
		super();
		Date now = new Date();		
		this.id = deviceID;
		this.registrationId =deviceID;
		this.name = deviceName;
		this.inserted = now;
		this.useClass=1;
	}

	public Device(String deviceID, String deviceName, String role, String note) {
		super();
		this.id = deviceID;
		this.name = deviceName;
		this.role = role;
		this.note = note;
		Date now = new Date();
		this.inserted = now;
		this.useClass=1;
	}	
	
	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public Device(String deviceID) {
		super();	
		this.id = deviceID;		
	}

	public String getId() {
		return id;
	}	

	public void setId(String deviceID) {
		this.id = deviceID;
	}

	public String getName() {
		return name;
	}

	public void setName(String deviceName) {
		this.name = deviceName;
	}	
	
	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}		
	
	
    public Link[] getObjectLinks() {
		return objectLinks;
	}

	public void setObjectLinks(Link[] objectLinks) {
		this.objectLinks = objectLinks;
	}

	public String getHostAddress() {
		return hostAddress;
	}

	public void setHostAddress(String hostAddress) {
		this.hostAddress = hostAddress;
	}

	public Integer getPort() {
		return port;
	}

	public void setPort(Integer port) {
		this.port = port;
	}

	public String getServerHostAddress() {
		return serverHostAddress;
	}

	public void setServerHostAddress(String serverHostAddress) {
		this.serverHostAddress = serverHostAddress;
	}

	public Integer getServerPort() {
		return serverPort;
	}

	public void setServerPort(Integer serverPort) {
		this.serverPort = serverPort;
	}

	public Long getLifeTimeInSec() {
		return lifeTimeInSec;
	}

	public void setLifeTimeInSec(Long lifeTimeInSec) {
		this.lifeTimeInSec = lifeTimeInSec;
	}

	public String getSmsNumber() {
		return smsNumber;
	}

	public void setSmsNumber(String smsNumber) {
		this.smsNumber = smsNumber;
	}

	public String getLwM2mVersion() {
		return lwM2mVersion;
	}

	public void setLwM2mVersion(String lwM2mVersion) {
		this.lwM2mVersion = lwM2mVersion;
	}

	public BindingMode getBindingMode() {
		return bindingMode;
	}

	public void setBindingMode(BindingMode bindingMode) {
		this.bindingMode = bindingMode;
	}

	public String getLinkPayload() {
		return linkPayload;
	}

	public void setLinkPayload(String linkPayload) {
		this.linkPayload = linkPayload;
	}

	public Date getRegistrationDate() {
		return registrationDate;
	}

	public void setRegistrationDate(Date registrationDate) {
		this.registrationDate = registrationDate;
	}

	public String getRegistrationId() {
		return registrationId;
	}

	public void setRegistrationId(String registrationId) {
		this.registrationId = registrationId;
	}

	public String getRootPath() {
		return rootPath;
	}

	public void setRootPath(String rootPath) {
		this.rootPath = rootPath;
	}
	
	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public RegType getRegType() {
		return regType;
	}

	public void setRegType(RegType regType) {
		this.regType = regType;
	}

	public Date getLastUpdate() {
		return lastUpdate;
	}

	public void setLastUpdate(Date lastUpdate) {
		this.lastUpdate = lastUpdate;
	}	

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}
	
	public Boolean getEnable() {
		return enable;
	}
	
	public void setEnable(Boolean enable) {
		this.enable = enable;
	}
	
	public Boolean getIsError() {
		return isError;
	}

	public void setIsError(Boolean isError) {
		this.isError = isError;
	}
	
	public String getStatus() {
		return status;
	}	

	public Integer getUseClass() {
		return useClass;
	}

	public void setUseClass(Integer useClass) {
		this.useClass = useClass;
	}
	
	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public void setStatus(String status) {
		this.status = status;
	}
		
	public String getConnection() {
		return connection;
	}

	public void setConnection(String connection) {
		this.connection = connection;
	}	
	
	public HierarchyItem getDomain() {
		return domain;
	}

	public void setDomain(HierarchyItem domain) {
		this.domain = domain;
	}

	public HierarchyItem getType() {
		return type;
	}

	public void setType(HierarchyItem type) {
		this.type = type;
	}				

	public List<DeviceExtendValue> getExtendValues() {
		return extendValues;
	}

	public void setExtendValues(List<DeviceExtendValue> extendValues) {
		this.extendValues = extendValues;
	}

	public Map<String, String> getValues() {
		
		Map<String,String> result = null;
		
		if(extendValues.size() != 0) {
			result = extendValues.stream().collect(Collectors.toMap(DeviceExtendValue::getLwM2mPath, DeviceExtendValue::getValue));
		}
		return result;
	}
	
	public void setValues(Map<String,String> values) {
		
		List<DeviceExtendValue> saveValues = new ArrayList<DeviceExtendValue>();
	
		for(String key : values.keySet()) {
			saveValues.add(new DeviceExtendValue(this, key, values.get(key), null));			
		}		
		
		this.extendValues = saveValues;
	}
	
	public Boolean getUseX509Cert() {
		return useX509Cert;
	}

	@JsonIgnore
	public PublicKey getRawPublicKey() {
		return rawPublicKey;
	}
	
	public void setRawPublicKey(PublicKey rawPublicKey) {
		this.rawPublicKey = rawPublicKey;
	}

	@JsonIgnore
	public String getIdentity() {
		return identity;
	}

	public void setIdentity(String identity) {
		this.identity = identity;
	}
	
	@JsonIgnore
	public Boolean isUseX509Cert() {
		return useX509Cert;
	}

	public void setUseX509Cert(Boolean useX509Cert) {
		this.useX509Cert = useX509Cert;
	}

	@JsonIgnore
	public Registration getRegistration() {
		
		Registration registration = null;		
			
		if(this.registrationId == null){
			this.registrationId = "virtual";
		}
		if(this.hostAddress == null){
			this.hostAddress = "127.0.0.1";
		}
		if(this.port == null){
			this.port = 0;
		}
		
		if(this.serverHostAddress == null){
			this.serverHostAddress = "0.0.0.0";
		}
		if(this.serverPort == null){
			this.serverPort = 0;
		}
		
		//Security 관련 Fomular로 처리된 부분 개선 필요
		Identity identity =	new Identity(new InetSocketAddress(this.hostAddress,this.port), this.identity, rawPublicKey, useX509Cert != null && useX509Cert ? this.id : null);
	
		Registration.Builder b = new Registration.Builder(this.registrationId, this.id, identity);
		
		b.bindingMode(this.bindingMode);
		b.lastUpdate(this.lastUpdate);
		b.lifeTimeInSec(this.lifeTimeInSec);
		b.lwM2mVersion(this.lwM2mVersion);
		b.registrationDate(this.registrationDate);

		if (this.smsNumber != null) {
			b.smsNumber(this.smsNumber);
		}
		
		if(this.linkPayload == null){		
			this.linkPayload ="</>";
		}
		
		b.objectLinks(Link.parse(this.linkPayload.getBytes()));
		
		registration = b.build();			
		
		return registration;	
	}

	public void update(Registration registration) {
		
		this.registrationDate = registration.getRegistrationDate();
    	this.bindingMode = registration.getBindingMode();
    	this.hostAddress = registration.getAddress().getHostAddress();
    	this.active = registration.isAlive();
    	this.lastUpdate = registration.getLastUpdate();
    	this.lifeTimeInSec = registration.getLifeTimeInSec();
    	this.linkPayload = Link.serialize(registration.getObjectLinks());
    	this.lwM2mVersion = registration.getLwM2mVersion();
    	this.objectLinks = registration.getObjectLinks();
    	this.port = registration.getPort();
    	this.registrationId = registration.getId();
    	this.rootPath = registration.getRootPath();    	
    	this.smsNumber = registration.getSmsNumber();
    	this.updated = new Date();
    	this.registrationId = registration.getId();   	
	}
	
	//2018.10.02
	@Override
	public int compareTo(Device o) {		
		return 0;
	}
}
