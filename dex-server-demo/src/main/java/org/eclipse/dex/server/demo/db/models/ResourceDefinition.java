package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name="lwm2m_resource", uniqueConstraints = { @UniqueConstraint( columnNames = { "object_seq", "id"})}, indexes = @Index(columnList = "object_seq, id"))
public class ResourceDefinition {

	@Transient
	public static String DEFAULT_FILTER = "seq,id,name,instanceName,operations,instancetype,mandatory,type,range,units,description,inserted,updated,permissions[create,delete,read,write,execute,observe,discover,inserted,updated,useClass]";
		
	@Id
//    @SequenceGenerator(name = "lwm2m_resource_seq", sequenceName = "lwm2m_resource_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "lwm2m_resource_seq") 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;	
	
	@Column(nullable = false)
	private Integer id;	
	
	@ManyToOne
	@JoinColumn(name = "object_seq", referencedColumnName = "seq")
	private ObjectDefinition object;	
	
	@Column(length=100)
	private String name;
	
	@Column(length=100)
	private String instanceName;
	
	@Column(length=20)
	private String operations;
	
	@Column(length=20)
	private String instancetype;
	
	private Boolean mandatory;

	@Column(length=20)
	private String type;
	
	@Column(length=150)
	private String resourceRange;
	
	@Column(length=100)
	private String units;	
	
	@Column(columnDefinition="TEXT")
	private String description;
	
	@Transient
	@JsonProperty
	private java.lang.Object permissions;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date updated;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date inserted;
	
	public ResourceDefinition() {
		
	}
	
	public ResourceDefinition(Integer id, ObjectDefinition object, String name, String instanceName, String description, 
			String operations, String instancetype, Boolean mandatory, String type, String resourceRange, String units) {
		super();
		this.id = id;		
		this.object = object;
		this.name = name;
		this.instanceName=instanceName;
		this.description = description;
		
		this.operations = operations;
		this.instancetype = instancetype;
		this.mandatory = mandatory;
		//this.mandatoryCode = 12;
		this.type = type;
		this.resourceRange = resourceRange;
		this.units = units;
		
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

	public String getOperations() {
		return operations;
	}

	public void setOperations(String operations) {
		this.operations = operations;
	}

	public String getInstanceName() {
		return instanceName;
	}

	public void setInstanceName(String instanceName) {
		this.instanceName = instanceName;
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

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getResourceRange() {
		return resourceRange;
	}

	public void setResourceRange(String resourceRange) {
		this.resourceRange = resourceRange;
	}

	public String getUnits() {
		return units;
	}

	public void setUnits(String units) {
		this.units = units;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public ObjectDefinition getObject() {
		return object;
	}

	public void setObject(ObjectDefinition object) {
		this.object = object;
	}

	public java.lang.Object getPermissions() {
		return permissions;
	}

	public void setPermissions(java.lang.Object permissions) {
		this.permissions = permissions;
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

	public void update(ResourceDefinition newObj) {
		
		this.object = newObj.object;
		this.name = newObj.name;
		this.instanceName=newObj.instanceName;
		this.description = newObj.description;
		
		this.operations = newObj.operations;
		this.instancetype = newObj.instancetype;
		this.mandatory = newObj.mandatory;		
		this.type = newObj.type;
		this.resourceRange = newObj.resourceRange;
		this.units = newObj.units;
		
	}
	
	@Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("ResourceDesc [id=").append(id).append(", name=").append(name).append(", operations=")
                .append(operations).append(", multiple=").append(instancetype).append(", mandatory=").append(mandatory)
                .append(", type=").append(type).append(", rangeEnumeration=").append(resourceRange)
                .append(", units=").append(units).append(", object=").append(object.getSeq()).append(", description=").append(description).append("]");
        return builder.toString();
    }	
	
}