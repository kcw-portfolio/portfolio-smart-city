package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import org.eclipse.dex.core.model.ResourceModel.Type;
import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="lwm2m_device_extend_value", uniqueConstraints = { @UniqueConstraint( columnNames = { "device_seq", "lwM2mPath" })})
public class DeviceExtendValue {
	
	//기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,endpoint,lwM2mPath,type,value,inserted,updated";
		
	@Id
//    @SequenceGenerator(name = "device_extend_value_seq", sequenceName = "device_extend_value_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "device_extend_value_seq") 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;		
	
	@JsonIdentityInfo(generator=ObjectIdGenerators.PropertyGenerator.class, property="id")
	@JsonIdentityReference(alwaysAsId=true)	
	@ManyToOne(fetch = FetchType.EAGER, optional = true)
	@JoinColumn(name = "device_seq", referencedColumnName="seq")
	private Device endpoint;
	
	@Column(length=100)
	private String lwM2mPath;
	
	private String value;		

	@Enumerated(EnumType.STRING)
	private Type type;		

	
//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;	

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;    
   

	public DeviceExtendValue() {
		
	}

	public DeviceExtendValue(Device endpoint, String lwM2mPath, String value, Type type) {
		super();
		
		Date now = new Date();		
	
		this.endpoint = endpoint;
		this.lwM2mPath = lwM2mPath;
		this.value = value;
		this.type = type;
		this.inserted = now;
		this.updated = now;
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public Device getEndpoint() {
		return endpoint;
	}

	public void setEndpoint(Device endpoint) {
		this.endpoint = endpoint;
	}

	public String getLwM2mPath() {
		return lwM2mPath;
	}

	public void setLwM2mPath(String lwM2mPath) {
		this.lwM2mPath = lwM2mPath;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public Type getType() {
		return type;
	}

	public void setType(Type type) {
		this.type = type;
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
