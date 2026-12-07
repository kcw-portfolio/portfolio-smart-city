package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name="lwm2m_observation_info", uniqueConstraints = { @UniqueConstraint( columnNames = { "endpoint", "path"})})
public class ObservationInfo {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "endpoint,path";
	
	@Id	
//	@SequenceGenerator(name = "ObservationInfo_Seq", sequenceName = "ObservationInfo_Seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "ObservationInfo_Seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;
	
	private String endpoint;
	private String path;
	
	private boolean observe;
	
	private boolean watch;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;
	
	public ObservationInfo(){ }
	
	public ObservationInfo(String endpoint, String path){
		this.endpoint = endpoint;
		this.path = path.startsWith("/") ? path : "/" + path;		
		this.inserted = new Date();
	}
	
	public ObservationInfo(Long seq, String endpoint, String path, Boolean observe, Boolean watch){
		this(endpoint, path, observe, watch);
		this.seq = seq;	
	}
	
	
	public ObservationInfo(String endpoint, String path, Boolean observe, Boolean watch){
		this.endpoint = endpoint;
		this.path = path.startsWith("/") ? path : "/" + path;		
		
		this.inserted = new Date();
		
		if(observe != null) {
			this.observe = observe;
		}
		
		if(watch != null) {
			this.watch = watch;
		}		
		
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

	public String getPath() {
		return path;
	}

	public void setPath(String path) {	
		this.path = path.startsWith("/") ? path : "/" + path;	
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	public boolean isObserve() {
		return observe;
	}

	public void setObserve(boolean observe) {
		this.observe = observe;
	}

	public boolean isWatch() {
		return watch;
	}

	public void setWatch(boolean watch) {
		this.watch = watch;
	}

	@Override
	public String toString() {
		return "ObservationInfo [seq=" + seq + ", endpoint=" + endpoint + ", path=" + path
				+ ", inserted=" + inserted + "]";
	}
	
}
