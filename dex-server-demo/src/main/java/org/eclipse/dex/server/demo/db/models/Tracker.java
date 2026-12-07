package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
public class Tracker {
	
	@Transient
	public static String DEFAULT_FILTER = "id,name,resourceCount,dataset,useClass,note,inserted,updated,(pms,user)[id,name]";	
	
	
	@Id
//	@SequenceGenerator(name = "Tracker_Seq", sequenceName = "Tracker_Seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "Tracker_Seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(length=100)
	private String name;
	
	private Integer resourceCount;

	@Column(columnDefinition="TEXT")
	private String dataset;
	
//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;	
	
	public Tracker() {
		Date now = new Date();
		this.inserted = now;		
	}
	public Tracker(String name, Integer resourceCount, String dataset) {	
		
		this.name = name;
		this.resourceCount = resourceCount;
		this.dataset = dataset;		
		this.inserted = new Date();
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Integer getResourceCount() {
		return resourceCount;
	}
	public void setResourceCount(Integer resourceCount) {
		this.resourceCount = resourceCount;
	}
	public String getDataset() {
		return dataset;
	}
	public void setDataset(String dataset) {
		this.dataset = dataset;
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
	@Override
	public String toString() {
		return "Tracker [id=" + id + ", name=" + name + ", resourceCount=" + resourceCount + ", dataset=" + dataset
				+ ", inserted=" + inserted + ", updated=" + updated + "]";
	}

	

}
