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
@Table(name = "eli_hrf_rfhr")
public class EliHrfRfhr {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,lkInfoId,rcvYmdHms,seqNo,obsvtId,obsvtNm,rfhrStatus,obsvtYmdhm,hrrf,pointX,pointY,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	@Id
//	@SequenceGenerator(name = "eli_hrf_rfhr_seq", sequenceName = "eli_hrf_rfhr_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "eli_hrf_rfhr_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column(name = "lk_info_id", columnDefinition = "varchar(80)", nullable = false)
	private String lkInfoId;

	@Column(name = "rcv_ymd_hms", columnDefinition = "varchar(14)", nullable = false)
	private String rcvYmdHms;

	@Column(name = "seq_no", columnDefinition = "numeric(8)", nullable = false)
	private Integer seqNo;

	@Column(name = "obsvt_id", columnDefinition = "varchar(17)")
	private String obsvtId;

	@Column(name = "obsvt_nm", columnDefinition = "varchar(170)")
	private String obsvtNm;

	@Column(name = "rfhr_status", columnDefinition = "numeric(15,2) default 0")
	private Double rfhrStatus;

	@Column(name = "obsvt_ymdhm", columnDefinition = "varchar(12)")
	private String obsvtYmdhm;

	@Column(name = "hrrf", columnDefinition = "numeric(15,2) default 0")
	private Double hrrf;

	@Column(name = "point_x", columnDefinition = "varchar(15) default 0")
	private String pointX;

	@Column(name = "point_y", columnDefinition = "varchar(15) default 0")
	private String pointY;
	
    @Column(name="note", columnDefinition="TEXT")
    private String note;

    @Column(name = "useClass", columnDefinition = "int default 1")
    private Integer useClass;

    @Column(name = "inserted", columnDefinition="timestamp not null default current_timestamp")
    @JsonFormat(shape= JsonFormat.Shape.STRING, pattern= JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date inserted;

    @Column(name="inserted_id")
    private Long insertedId;

    @Column(name="inserted_ip")
    private String insertedIp;

    @Column(name="updated", columnDefinition="TIMESTAMP DEFAULT NULL")
    @JsonFormat(shape= JsonFormat.Shape.STRING, pattern= JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date updated;

    @Column(name = "updated_id")
    private Long updatedId;

    @Column(name = "updated_ip")
    private String updatedIp;

	public EliHrfRfhr() {
	}

	public EliHrfRfhr(Long seq, String lkInfoId, String rcvYmdHms, Integer seqNo, String obsvtId, String obsvtNm, Double rfhrStatus, String obsvtYmdhm, Double hrrf, String pointX, String pointY, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		this.seq = seq;
		this.lkInfoId = lkInfoId;
		this.rcvYmdHms = rcvYmdHms;
		this.seqNo = seqNo;
		this.obsvtId = obsvtId;
		this.obsvtNm = obsvtNm;
		this.rfhrStatus = rfhrStatus;
		this.obsvtYmdhm = obsvtYmdhm;
		this.hrrf = hrrf;
		this.pointX = pointX;
		this.pointY = pointY;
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

	public String getObsvtId() {
		return obsvtId;
	}

	public void setObsvtId(String obsvtId) {
		this.obsvtId = obsvtId;
	}

	public String getObsvtNm() {
		return obsvtNm;
	}

	public void setObsvtNm(String obsvtNm) {
		this.obsvtNm = obsvtNm;
	}

	public Double getRfhrStatus() {
		return rfhrStatus;
	}

	public void setRfhrStatus(Double rfhrStatus) {
		this.rfhrStatus = rfhrStatus;
	}

	public String getObsvtYmdhm() {
		return obsvtYmdhm;
	}

	public void setObsvtYmdhm(String obsvtYmdhm) {
		this.obsvtYmdhm = obsvtYmdhm;
	}

	public Double getHrrf() {
		return hrrf;
	}

	public void setHrrf(Double hrrf) {
		this.hrrf = hrrf;
	}

	public String getPointX() {
		return pointX;
	}

	public void setPointX(String pointX) {
		this.pointX = pointX;
	}

	public String getPointY() {
		return pointY;
	}

	public void setPointY(String pointY) {
		this.pointY = pointY;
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
