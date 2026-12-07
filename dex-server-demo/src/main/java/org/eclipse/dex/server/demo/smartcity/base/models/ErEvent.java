package org.eclipse.dex.server.demo.smartcity.base.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "er_event")
public class ErEvent<T> {

	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,eventType,eventYmdhms,eventStatus,user[seq,id,name,name_en,phone,email,alias,note,inserted,updated,useClass,level[seq,id,name,name_en,note,useClass,inserted,updated,permissions],permission[seq,id,name,name_en,script,script_en,useValue,chain,note,useClass,inserted,updated,userRightValues]],domain,userRightValues,userIp,serviceId,content,serviceType,ocNo,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	@Id
	// @SequenceGenerator(name = "er_event_seq_gen", sequenceName = "er_event_seq",
	// allocationSize = 1)
	// @GeneratedValue(strategy = GenerationType.AUTO, generator =
	// "er_event_seq_gen")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	// 1.Event 2.Error
	@Column(name = "event_type", columnDefinition = "int default 1")
	private Integer eventType;

	@Column(name = "event_ymdhms")
	public String eventYmdhms;

	// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
	@Column(name = "event_status", columnDefinition = "int default 1")
	private Integer eventStatus;

//	@ManyToOne
//	// @JsonIgnoreProperties({"domain"})
//	@JoinColumns({ @JoinColumn(name = "user_seq", nullable = true) })
//	private User user;
	@Column(name = "user_id")
	private String userId;

	@Column(name = "user_ip")
	private String userIp;

	@Column(name = "service_id")
	private Long serviceId;

	@Transient
	private T content;

	// 1.119 2.112 3.112v 4.society
	@Column(name = "service_type")
	private String serviceType;

	// 이벤트 목록에서 이벤트 구별을 위한 발생번호/송신번호/사건번호 기록
	@Column(name = "ocNo")
	private String ocNo;

	@Column(name = "note", columnDefinition = "TEXT")
	private String note;

	@Column(name = "useClass", columnDefinition = "int default 1")
	private Integer useClass;
	
	//상황전파
	@Column(name = "spread_whether", columnDefinition = "int default 0")
	private Integer spreadWhether;
	
	@Column(name = "spread_content", columnDefinition = "TEXT")
	private String spreadContent;
	
	@Column(name = "spread_inserted")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date spreadInserted;
	
	@Column(name = "spread_id")
	private String spreadId;
	
	@Column(name = "spread_tel")
	private String spreadTel;

	@Column(name = "inserted", columnDefinition = "timestamp not null default current_timestamp")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@Column(name = "inserted_id")
	private Long insertedId;

	@Column(name = "inserted_ip")
	private String insertedIp;

	@Column(name = "updated", columnDefinition = "TIMESTAMP DEFAULT NULL")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date updated;

	@Column(name = "updated_id")
	private Long updatedId;

	@Column(name = "updated_ip")
	private String updatedIp;

	public ErEvent() {
	}
	
	public ErEvent(Long seq, Integer eventType, String eventYmdhms, Integer eventStatus, String userId, String userIp, Long serviceId, T content, String serviceType, String ocNo, String note, Integer useClass, Integer spreadWhether, String spreadContent, Date spreadInserted, String spreadId, String spreadTel, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		super();
		this.seq = seq;
		this.eventType = eventType;
		this.eventYmdhms = eventYmdhms;
		this.eventStatus = eventStatus;
		this.userId = userId;
		this.userIp = userIp;
		this.serviceId = serviceId;
		this.content = content;
		this.serviceType = serviceType;
		this.ocNo = ocNo;
		this.note = note;
		this.useClass = useClass;
		this.spreadWhether = spreadWhether;
		this.spreadContent = spreadContent;
		this.spreadInserted = spreadInserted;
		this.spreadId = spreadId;
		this.spreadTel = spreadTel;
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

	public String getUserIp() {
		return userIp;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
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

	public T getContent() {
		return content;
	}

	public void setContent(T content) {
		this.content = content;
	}

	public String getServiceType() {
		return serviceType;
	}

	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
	}

	public String getOcNo() {
		return ocNo;
	}

	public void setOcNo(String ocNo) {
		this.ocNo = ocNo;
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
	
	// 상황전파
	public Integer getSpreadWhether() {
		return spreadWhether;
	}

	public void setSpreadWhether(Integer spreadWhether) {
		this.spreadWhether = spreadWhether;
	}

	public String getSpreadContent() {
		return spreadContent;
	}

	public void setSpreadContent(String spreadContent) {
		this.spreadContent = spreadContent;
	}

	public Date getSpreadInserted() {
		return spreadInserted;
	}

	public void setSpreadInserted(Date spreadInserted) {
		this.spreadInserted = spreadInserted;
	}

	public String getSpreadId() {
		return spreadId;
	}
	
	public void setSpreadId(String spreadId) {
		this.spreadId = spreadId;
	}
	
	public String getSpreadTel() {
		return spreadTel;
	}

	public void setSpreadTel(String spreadTel) {
		this.spreadTel = spreadTel;
	}

	@Override
	public String toString() {
		return "ErEvent [seq=" + seq + ", eventType=" + eventType + ", eventYmdhms=" + eventYmdhms + ", eventStatus="
				+ eventStatus + ", userId=" + userId + ", userIp=" + userIp + ", serviceId=" + serviceId + ", content="
				+ content + ", serviceType=" + serviceType + ", ocNo=" + ocNo + ", note=" + note + ", useClass="
				+ useClass + ", spreadWhether=" + spreadWhether + ", spreadContent=" + spreadContent
				+ ", spreadInserted=" + spreadInserted + ", spreadId=" + spreadId + ", spreadTel=" + spreadTel
				+ ", inserted=" + inserted + ", insertedId=" + insertedId + ", insertedIp=" + insertedIp + ", updated="
				+ updated + ", updatedId=" + updatedId + ", updatedIp=" + updatedIp + "]";
	}

	public static class ErEventDto<T> {
		private Long seq;
		private Integer eventType;
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		public Date eventYmdhms;
		private Integer eventStatus;
		private String userId;
		private String userIp;
		private Long serviceId;
		@Transient
		private T content;
		private String serviceType;
		private String ocNo;
		private String note;
		//상황전파
		private Integer spreadWhether;
		private String spreadContent;
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date spreadInserted;
		private String spreadId;
		private String spreadTel;
		private Integer useClass;
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date inserted;
		private Long insertedId;
		private String insertedIp;
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date updated;
		private Long updatedId;
		private String updatedIp;

		public ErEventDto() {
		}
		
		public ErEventDto(Long seq, Integer eventType, Date eventYmdhms, Integer eventStatus, String userId,
				String userIp, Long serviceId, T content, String serviceType, String ocNo, String note, Integer spreadWhether,
				String spreadContent, Date spreadInserted, String spreadId, String spreadTel,
				Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId,
				String updatedIp) {
			this.seq = seq;
			this.eventType = eventType;
			this.eventYmdhms = eventYmdhms;
			this.eventStatus = eventStatus;
			this.userId = userId;
			this.userIp = userIp;
			this.serviceId = serviceId;
			this.content = content;
			this.serviceType = serviceType;
			this.ocNo = ocNo;
			this.note = note;
			this.spreadWhether = spreadWhether;
			this.spreadContent = spreadContent;
			this.spreadInserted = spreadInserted;
			this.spreadId = spreadId;
			this.spreadTel = spreadTel;
			this.useClass = useClass;
			this.inserted = inserted;
			this.insertedId = insertedId;
			this.insertedIp = insertedIp;
			this.updated = updated;
			this.updatedId = updatedId;
			this.updatedIp = updatedIp;
		}

		@Override
		public String toString() {
			return "ErEventDto [seq=" + seq + ", eventType=" + eventType + ", eventYmdhms=" + eventYmdhms
					+ ", eventStatus=" + eventStatus + ", userId=" + userId + ", userIp=" + userIp + ", serviceId="
					+ serviceId + ", content=" + content + ", serviceType=" + serviceType + ", ocNo=" + ocNo + ", note="
					+ note + ", spreadWhether=" + spreadWhether + ", spreadContent=" + spreadContent
					+ ", spreadInserted=" + spreadInserted + ", spreadId=" + spreadId + ", spreadTel=" + spreadTel
					+ ", useClass=" + useClass + ", inserted=" + inserted + ", insertedId=" + insertedId
					+ ", insertedIp=" + insertedIp + ", updated=" + updated + ", updatedId=" + updatedId
					+ ", updatedIp=" + updatedIp + "]";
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

		public Date getEventYmdhms() {
			return eventYmdhms;
		}

		public void setEventYmdhms(Date eventYmdhms) {
			this.eventYmdhms = eventYmdhms;
		}

		public Integer getEventStatus() {
			return eventStatus;
		}

		public void setEventStatus(Integer eventStatus) {
			this.eventStatus = eventStatus;
		}

		public String getUserId() {
			return userId;
		}

		public void setUserId(String userId) {
			this.userId = userId;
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

		public T getContent() {
			return content;
		}

		public void setContent(T content) {
			this.content = content;
		}

		public String getServiceType() {
			return serviceType;
		}

		public void setServiceType(String serviceType) {
			this.serviceType = serviceType;
		}

		public String getOcNo() {
			return ocNo;
		}

		public void setOcNo(String ocNo) {
			this.ocNo = ocNo;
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
		
		// 상황전파

		public Integer getSpreadWhether() {
			return spreadWhether;
		}

		public void setSpreadWhether(Integer spreadWhether) {
			this.spreadWhether = spreadWhether;
		}

		public String getSpreadContent() {
			return spreadContent;
		}

		public void setSpreadContent(String spreadContent) {
			this.spreadContent = spreadContent;
		}

		public Date getSpreadInserted() {
			return spreadInserted;
		}

		public void setSpreadInserted(Date spreadInserted) {
			this.spreadInserted = spreadInserted;
		}

		public String getSpreadId() {
			return spreadId;
		}

		public void setSpreadId(String spreadId) {
			this.spreadId = spreadId;
		}
		
		public String getSpreadTel() {
			return spreadTel;
		}

		public void setSpreadTel(String spreadTel) {
			this.spreadTel = spreadTel;
		}

	}

}