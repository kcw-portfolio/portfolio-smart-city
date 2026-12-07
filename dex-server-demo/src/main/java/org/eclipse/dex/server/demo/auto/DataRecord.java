package org.eclipse.dex.server.demo.auto;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
public class DataRecord {
	
	@Id
	@SequenceGenerator(name = "DataRecord_Seq", sequenceName = "DataRecord_Seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "DataRecord_Seq")
	private Long seq;
	
	@Column(length=100)
	private String endpoint;
	
	@Column(length=50)
	private String node;
	
	private Integer objectId;
	
	private Integer objectInstanceId;
	
	private Integer resourceId;
	
	private Integer resourceInstanceId;
	
	private String value;
	
	private String valueLog;
	
	@Column(length=20)	
	private String valueType;
		
	private String note;
	
	private Integer useClass;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;	
	
	public DataRecord() {
		Date now = new Date();
		this.inserted = now;
	}
	
	public DataRecord(String endpoint, Integer objectId, Integer objectInstanceId, Integer resourceId, String value, String valueType) {
		this.endpoint = endpoint;	
		this.objectId = objectId;
		this.objectInstanceId = objectInstanceId;
		this.resourceId = resourceId;
		this.value = value;
		this.valueType = valueType;
		this.inserted = new Date();
	}
	
	public DataRecord(String endpoint, String node, Integer objectId, Integer objectInstanceId, Integer resourceId, String value, String valueType) {
		this(endpoint, objectId, objectInstanceId, resourceId, value, valueType);	
		this.node = node;	
	}
	
	public DataRecord(String endpoint, String node, Integer objectId, Integer objectInstanceId, Integer resourceId, Integer resourceInstanceId, String value, String valueType) {
		this(endpoint, node, objectId, objectInstanceId, resourceId, value, valueType);
		this.resourceInstanceId = resourceInstanceId;		
	}	
	
	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public String getEndpoint() {
		return endpoint;
	}
	public void setEndpoint(String endpoint) {
		this.endpoint = endpoint;
	}
	public Integer getObjectId() {
		return objectId;
	}
	public void setObjectId(Integer objectId) {
		this.objectId = objectId;
	}
	public Integer getObjectInstanceId() {
		return objectInstanceId;
	}
	public void setObjectInstanceId(Integer objectInstanceId) {
		this.objectInstanceId = objectInstanceId;
	}
	public Integer getResourceId() {
		return resourceId;
	}
	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
	}
	public Integer getResourceInstanceId() {
		return resourceInstanceId;
	}
	public void setResourceInstanceId(Integer resourceInstanceId) {
		this.resourceInstanceId = resourceInstanceId;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}	
	public String getValueLog() {
		return valueLog;
	}
	public void setValueLog(String valueLog) {
		this.valueLog = valueLog;
	}	
	public String getNode() {
		return node;
	}
	public void setNode(String node) {
		this.node = node;
	}
	public String getValueType() {
		return valueType;
	}
	public void setValueType(String valueType) {
		this.valueType = valueType;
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
	
}
