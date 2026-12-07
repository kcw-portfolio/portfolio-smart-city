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
@Table(name = "eli_kma_inform")
public class EliKmaInform {

	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,lkInfoId,rcvYmdHms,seqNo,kmaYmdhms,kmaSeqNo,kmaTitle,kmaStatCtnt,kmaStatArea,kmaPwVl,kmaCdStn,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	@Id
//	@SequenceGenerator(name = "eli_kma_inform_seq", sequenceName = "eli_kma_inform_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "eli_kma_inform_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column(name = "lk_info_id", columnDefinition = "varchar(80)", nullable = false)
	private String lkInfoId;

	@Column(name = "rcv_ymd_hms", columnDefinition = "varchar(14)", nullable = false)
	private String rcvYmdHms;

	@Column(name = "seq_no", columnDefinition = "numeric(8)", nullable = false)
	private Integer seqNo;

	@Column(name = "kma_ymdhms", columnDefinition = "varchar(14)")
	private String kmaYmdhms;

	@Column(name = "kma_seq_no", columnDefinition = "numeric(15,2) default 0")
	private Double kmaSeqNo;

	@Column(name = "kma_title", columnDefinition = "varchar(170)")
	private String kmaTitle;

	@Column(name = "kma_stat_ctnt", columnDefinition = "varchar(2000)")
	private String kmaStatCtnt;

	@Column(name = "kma_sect_area", columnDefinition = "varchar(2000)")
	private String kmaStatArea;

	@Column(name = "kma_pw_vl", columnDefinition = "varchar(2000)")
	private String kmaPwVl;

	@Column(name = "kma_cd_stn", columnDefinition = "varchar(40)")
	private String kmaCdStn;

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

	public EliKmaInform() {
	}

	public EliKmaInform(Long seq, String lkInfoId, String rcvYmdHms, Integer seqNo, String kmaYmdhms, Double kmaSeqNo, String kmaTitle, String kmaStatCtnt, String kmaStatArea, String kmaPwVl, String kmaCdStn, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		this.seq = seq;
		this.lkInfoId = lkInfoId;
		this.rcvYmdHms = rcvYmdHms;
		this.seqNo = seqNo;
		this.kmaYmdhms = kmaYmdhms;
		this.kmaSeqNo = kmaSeqNo;
		this.kmaTitle = kmaTitle;
		this.kmaStatCtnt = kmaStatCtnt;
		this.kmaStatArea = kmaStatArea;
		this.kmaPwVl = kmaPwVl;
		this.kmaCdStn = kmaCdStn;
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

	public Integer getSeqNo() {
		return seqNo;
	}

	public void setSeqNo(Integer seqNo) {
		this.seqNo = seqNo;
	}

	public String getKmaYmdhms() {
		return kmaYmdhms;
	}

	public void setKmaYmdhms(String kmaYmdhms) {
		this.kmaYmdhms = kmaYmdhms;
	}

	public Double getKmaSeqNo() {
		return kmaSeqNo;
	}

	public void setKmaSeqNo(Double kmaSeqNo) {
		this.kmaSeqNo = kmaSeqNo;
	}

	public String getKmaTitle() {
		return kmaTitle;
	}

	public void setKmaTitle(String kmaTitle) {
		this.kmaTitle = kmaTitle;
	}

	public String getKmaStatCtnt() {
		return kmaStatCtnt;
	}

	public void setKmaStatCtnt(String kmaStatCtnt) {
		this.kmaStatCtnt = kmaStatCtnt;
	}

	public String getKmaStatArea() {
		return kmaStatArea;
	}

	public void setKmaStatArea(String kmaStatArea) {
		this.kmaStatArea = kmaStatArea;
	}

	public String getKmaPwVl() {
		return kmaPwVl;
	}

	public void setKmaPwVl(String kmaPwVl) {
		this.kmaPwVl = kmaPwVl;
	}

	public String getKmaCdStn() {
		return kmaCdStn;
	}

	public void setKmaCdStn(String kmaCdStn) {
		this.kmaCdStn = kmaCdStn;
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
