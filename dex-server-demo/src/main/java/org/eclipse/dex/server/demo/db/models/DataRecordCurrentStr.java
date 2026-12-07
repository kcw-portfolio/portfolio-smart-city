package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.eclipse.dex.server.demo.auto.DataRecord;
import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "datarecord_current_str", uniqueConstraints = { @UniqueConstraint( columnNames = { "endpoint", "objectId",  "objectInstanceId", "resourceId", "resourceInstanceId"})})
public class DataRecordCurrentStr {
	
	@Id
//	@SequenceGenerator(name = "DataRecordCurrentStr_Seq", sequenceName = "DataRecordCurrentStr_Seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "DataRecordCurrentStr_Seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;
	
	@Column(length=100)
	private String endpoint;
	
	@Column(length=50)
	private String node;
	
	private Integer objectId;
	
	private Integer objectInstanceId;
	
	private Integer resourceId;
	
	private Integer resourceInstanceId;
	
	@Column(length=200)
	private String url;	

	@Column(columnDefinition="text")
	private String value;

//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;	
	
	public DataRecordCurrentStr() {
		Date now = new Date();
		this.inserted = now;		
	}
	public DataRecordCurrentStr(String endpoint, String node, Integer objectId, Integer objectInstanceId, Integer resourceId, String url) {
		this.endpoint = endpoint;
		this.node = node;
		this.objectId = objectId;
		this.objectInstanceId = objectInstanceId;
		this.resourceId = resourceId;		
		this.url = url;
		this.inserted = new Date();
		this.updated = this.inserted;
	}
	
	public DataRecordCurrentStr(String endpoint, String node, Integer objectId, Integer objectInstanceId, Integer resourceId, Integer resourceInstanceId, String url, String value) {
		this.endpoint = endpoint;
		this.node = node;
		this.objectId = objectId;
		this.objectInstanceId = objectInstanceId;
		this.resourceId = resourceId;		
		this.resourceInstanceId = resourceInstanceId;
		this.url = url;
		this.value = value;		
		this.inserted = new Date();
	}
	
	public DataRecordCurrentStr(DataRecord dataRecord) {
		this.endpoint = dataRecord.getEndpoint();
		this.node = dataRecord.getNode();
		this.objectId = dataRecord.getObjectId();
		this.objectInstanceId = dataRecord.getObjectInstanceId();
		this.resourceId = dataRecord.getResourceId();		
		this.resourceInstanceId = dataRecord.getResourceInstanceId();		
		this.value = dataRecord.getValue();	
		this.inserted = new Date();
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
	public String getNode() {
		return node;
	}
	public void setNode(String node) {
		this.node = node;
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
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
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
