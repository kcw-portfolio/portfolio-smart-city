package org.eclipse.dex.server.demo.db.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;
import org.hibernate.annotations.Formula;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.AccessMode;

@Entity
@Table(name="lwm2m_object")
public class ObjectDefinition {

	@Transient
	public static String DEFAULT_ORDER_STRING = "id";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,id,name,instancetype,mandatory,description,version,resourceCount,inserted,updated,permissions[create,delete,read,write,execute,observe,discover,resourceCount,inserted,updated,useClass]";

	@Id
//    @SequenceGenerator(name = "lwm2m_object_seq", sequenceName = "lwm2m_object_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "lwm2m_object_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;	

	@Column(unique = true, nullable = false)
	private Integer id;

	@Column(length = 100)
	private String name;
	
	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(length = 20)
	private String version;	
	
	@Column(length = 20)	
	private String instancetype;

	@Column(length = 20)
	private Boolean mandatory;
		
	@Column(length = 50)
	private String urn;			
	
	@Column(length = 10)
	private String lwm2mVersion;		
	
	@Column(columnDefinition="TEXT")
	private String description2;	

	@OneToMany(fetch = FetchType.EAGER, mappedBy = "object", cascade = CascadeType.ALL, targetEntity = ResourceDefinition.class)
	@JsonIgnore
	private List<ResourceDefinition> resourcedefs = new ArrayList<ResourceDefinition>();
	
	@Schema(accessMode = AccessMode.READ_ONLY)
	@Formula(value = "(SELECT count(*) FROM lwm2m_resource r WHERE r.object_seq = seq)")
	private Long resourceCount;

	@Schema(accessMode = AccessMode.READ_ONLY)
	@Transient
	@JsonProperty
	private java.lang.Object permissions;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date updated;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date inserted;

	public ObjectDefinition() {
		
	}
	
	public ObjectDefinition(int id) {
		this.id = id;
	}

	public ObjectDefinition(Integer id, String name, String description, String version, String instanceType, Boolean mandatory) {
		super();
		this.id = id;
		this.name = name;
		this.description = description;

		if (version == null || "".equals(version)) {
			this.version = "1.0";
		} else {
			this.version = version;
		}
		this.instancetype = instanceType;
		this.mandatory = mandatory;
	}

	public ObjectDefinition(Integer id, String name, String description, String version, String instanceType, Boolean mandatory,
			List<ResourceDefinition> resourcedefs) {
		super();
		this.id = id;
		this.name = name;
		this.description = description;
		this.version = version;
		this.instancetype = instanceType;
		this.mandatory = mandatory;
		this.resourcedefs = resourcedefs;
	}
	
	public ObjectDefinition(Integer id, String name, String description, String version, String instanceType, Boolean mandatory, String urn, String description2, 
			String lwm2mVersion) {
		super();
		this.id = id;
		this.name = name;
		this.description = description;
		this.version = version;
		this.instancetype = instanceType;
		this.mandatory = mandatory;
		this.urn = urn;
		this.description2 = description2;
		this.lwm2mVersion = lwm2mVersion;		
	}
	
	public ObjectDefinition(Integer id, String name, String description, String version, String instanceType, Boolean mandatory, String urn, String description2, 
			String lwm2mVersion, List<ResourceDefinition> resourcedefs) {		
		this(id, name, description, version, instanceType, mandatory, urn, description2, lwm2mVersion);		
		this.resourcedefs = resourcedefs;
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getInstancetype() {
		return instancetype;
	}

	public void setInstancetype(String instancetype) {
		this.instancetype = instancetype;
	}

	public Boolean isMandatory() {
		return mandatory;
	}

	public void setMandatory(Boolean mandatory) {
		this.mandatory = mandatory;
	}

	public List<ResourceDefinition> getResourcedefs() {
		return resourcedefs;
	}

	public void setResourcedefs(List<ResourceDefinition> resourcedefs) {
		this.resourcedefs = resourcedefs;
	}

	public Long getResourceCount() {
		return resourceCount;
	}

	public void setResourceCount(Long resourceCount) {
		this.resourceCount = resourceCount;
	}
	
	public java.lang.Object getPermissions() {
		return permissions;
	}

	public void setPermissions(java.lang.Object permissions) {
		this.permissions = permissions;
	}	

	public String getUrn() {
		return urn;
	}

	public void setUrn(String urn) {
		this.urn = urn;
	}

	public String getLwm2mVersion() {
		return lwm2mVersion;
	}

	public void setLwm2mVersion(String lwm2mVersion) {
		this.lwm2mVersion = lwm2mVersion;
	}

	public String getDescription2() {
		return description2;
	}

	public void setDescription2(String description2) {
		this.description2 = description2;
	}

	public Boolean getMandatory() {
		return mandatory;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	public void update(ObjectDefinition newObj) {
		this.name = newObj.name;
		this.description = newObj.description;
		this.version = newObj.version;
		this.instancetype = newObj.instancetype;
		this.mandatory = newObj.mandatory;

	}

	@Override
	public String toString() {
		return "Object [id=" + id + ", name=" + name + ", description=" + description + ", version=" + version
				+ ", instanceType=" + instancetype + ", mandatory=" + mandatory + ", resourcedefs=" + resourcedefs
				+ ", resourceCount=" + resourceCount + "]";
	}
}