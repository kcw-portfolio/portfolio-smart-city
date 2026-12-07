package org.eclipse.dex.server.demo.smartcity.base.dto;

import java.util.Date;

import org.eclipse.dex.server.demo.db.models.User;

public class ErEventInputDto {
	
	private Long seq;
	private Integer eventType;
	private String eventYmdhms;
	private Integer eventStatus;
	private User user;
	private String userIp;
	private Long serviceId;
	private Content content;
	private String serviceType;
	private String note;
	private Integer useClass;
	private Date inserted;
	private Long insertedId;
	private String insertedIp;
	private Date updated;
	private Long updatedId;
	private String updatedIp;
	
	public ErEventInputDto() {
		super();
	}

	public ErEventInputDto(Long seq, Integer eventType, String eventYmdhms, Integer eventStatus, User user, String userIp, Long serviceId, Content content, String serviceType, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		super();
		this.seq = seq;
		this.eventType = eventType;
		this.eventYmdhms = eventYmdhms;
		this.eventStatus = eventStatus;
		this.user = user;
		this.userIp = userIp;
		this.serviceId = serviceId;
		this.content = content;
		this.serviceType = serviceType;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.insertedId = insertedId;
		this.insertedIp = insertedIp;
		this.updated = updated;
		this.updatedId = updatedId;
		this.updatedIp = updatedIp;
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public Integer getEventType() {
		return eventType;
	}

	public void setEventType(Integer eventType) {
		this.eventType = eventType;
	}

	public String getEventYmdhms() {
		return eventYmdhms;
	}

	public void setEventYmdhms(String eventYmdhms) {
		this.eventYmdhms = eventYmdhms;
	}

	public Integer getEventStatus() {
		return eventStatus;
	}

	public void setEventStatus(Integer eventStatus) {
		this.eventStatus = eventStatus;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getUserIp() {
		return userIp;
	}

	public void setUserIp(String userIp) {
		this.userIp = userIp;
	}

	public Long getServiceId() {
		return serviceId;
	}

	public void setServiceId(Long serviceId) {
		this.serviceId = serviceId;
	}

	public Content getContent() {
		return content;
	}

	public void setContent(Content content) {
		this.content = content;
	}

	public String getServiceType() {
		return serviceType;
	}

	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Integer getUseClass() {
		return useClass;
	}

	public void setUseClass(Integer useClass) {
		this.useClass = useClass;
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	public Long getInsertedId() {
		return insertedId;
	}

	public void setInsertedId(Long insertedId) {
		this.insertedId = insertedId;
	}

	public String getInsertedIp() {
		return insertedIp;
	}

	public void setInsertedIp(String insertedIp) {
		this.insertedIp = insertedIp;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Long getUpdatedId() {
		return updatedId;
	}

	public void setUpdatedId(Long updatedId) {
		this.updatedId = updatedId;
	}

	public String getUpdatedIp() {
		return updatedIp;
	}

	public void setUpdatedIp(String updatedIp) {
		this.updatedIp = updatedIp;
	}
	
}
