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
@Table(name = "eli_rtsa_occurid")
public class EliRtsaOccurid {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,lkInfoId,rcvYmdHms,seqNo,stdLinkId,roadName,measureTime,typeOther,rgsDate,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";
	
	@Id
//	@SequenceGenerator(name = "eli_rtsa_occurid_seq", sequenceName = "eli_rtsa_occurid_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "eli_rtsa_occurid_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column(name = "lk_info_id", columnDefinition = "varchar(80)", nullable = false)
	private String lkInfoId;

	@Column(name = "rcv_ymd_hms", columnDefinition = "varchar(14)", nullable = false)
	private String rcvYmdHms;

	@Column(name = "seq_no", columnDefinition = "numeric(8)", nullable = false)
	private Long seqNo;

	@Column(name = "std_link_id", columnDefinition = "varchar(40)")
	private String stdLinkId;

	@Column(name = "road_name", columnDefinition = "varchar(170)")
	private String roadName;

	@Column(name = "measure_time", columnDefinition = "varchar(14)")
	private String measureTime;

	@Column(name = "type_other", columnDefinition = "varchar(251)")
	private String typeOther;

	@Column(name = "rgs_date", columnDefinition = "date")
	private Date rgsDate;

	@Column(name = "note", columnDefinition = "TEXT")
	private String note;

	@Column(name = "useClass", columnDefinition = "int default 1")
	private Integer useClass;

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

	public EliRtsaOccurid() {
	}

	public EliRtsaOccurid(Long seq, String lkInfoId, String rcvYmdHms, Long seqNo, String stdLinkId, String roadName, String measureTime, String typeOther, Date rgsDate, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		this.seq = seq;
		this.lkInfoId = lkInfoId;
		this.rcvYmdHms = rcvYmdHms;
		this.seqNo = seqNo;
		this.stdLinkId = stdLinkId;
		this.roadName = roadName;
		this.measureTime = measureTime;
		this.typeOther = typeOther;
		this.rgsDate = rgsDate;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.insertedId = insertedId;
		this.insertedIp = insertedIp;
		this.updated = updated;
		this.updatedId = updatedId;
		this.updatedIp = updatedIp;
	}

	public static String getDEFAULT_ORDER_STRING() {
		return DEFAULT_ORDER_STRING;
	}

	public static void setDEFAULT_ORDER_STRING(String dEFAULT_ORDER_STRING) {
		DEFAULT_ORDER_STRING = dEFAULT_ORDER_STRING;
	}

	public static String getDEFAULT_FILTER() {
		return DEFAULT_FILTER;
	}

	public static void setDEFAULT_FILTER(String dEFAULT_FILTER) {
		DEFAULT_FILTER = dEFAULT_FILTER;
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public String getLkInfoId() {
		return lkInfoId;
	}

	public void setLkInfoId(String lkInfoId) {
		this.lkInfoId = lkInfoId;
	}

	public String getRcvYmdHms() {
		return rcvYmdHms;
	}

	public void setRcvYmdHms(String rcvYmdHms) {
		this.rcvYmdHms = rcvYmdHms;
	}

	public Long getSeqNo() {
		return seqNo;
	}

	public void setSeqNo(Long seqNo) {
		this.seqNo = seqNo;
	}

	public String getStdLinkId() {
		return stdLinkId;
	}

	public void setStdLinkId(String stdLinkId) {
		this.stdLinkId = stdLinkId;
	}

	public String getRoadName() {
		return roadName;
	}

	public void setRoadName(String roadName) {
		this.roadName = roadName;
	}

	public String getMeasureTime() {
		return measureTime;
	}

	public void setMeasureTime(String measureTime) {
		this.measureTime = measureTime;
	}

	public String getTypeOther() {
		return typeOther;
	}

	public void setTypeOther(String typeOther) {
		this.typeOther = typeOther;
	}

	public Date getRgsDate() {
		return rgsDate;
	}

	public void setRgsDate(Date rgsDate) {
		this.rgsDate = rgsDate;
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
