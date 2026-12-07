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
@Table(name = "eli_nem_emre")
public class EliNemEmre {

	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,rcvYmdHms,amt,seqNo,equpCd,areaCdH,aseqNo,areaName,company,equpName,areaCd,lkInfoId,ownerName,pointX,pointY,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	@Id
//	@SequenceGenerator(name = "eli_nem_emre_seq", sequenceName = "eli_nem_emre_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "eli_nem_emre_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column(name = "rcv_ymd_hms", columnDefinition = "varchar(14)", nullable = false)
	private String rcvYmdHms;

	@Column(name = "amt", columnDefinition = "numeric(5,0) default 0")
	private Double amt;

	@Column(name = "seq_no", columnDefinition = "numeric(8)", nullable = false)
	private Integer seqNo;

	@Column(name = "equp_cd", columnDefinition = "varchar(40)")
	private String equpCd;

	@Column(name = "area_cd_h", columnDefinition = "varchar(40)")
	private String areaCdH;

	@Column(name = "aseq_no", columnDefinition = "varchar(40)")
	private String aseqNo;

	@Column(name = "area_name", columnDefinition = "varchar(170)")
	private String areaName;

	@Column(name = "company", columnDefinition = "varchar(170)")
	private String company;

	@Column(name = "equp_name", columnDefinition = "varchar(170)")
	private String equpName;

	@Column(name = "area_cd", columnDefinition = "varchar(40)")
	private String areaCd;

	@Column(name = "lk_info_id", columnDefinition = "varchar(80)", nullable = false)
	private String lkInfoId;

	@Column(name = "owner_name", columnDefinition = "varchar(170)")
	private String ownerName;

	@Column(name = "point_x", columnDefinition = "varchar(15) default 0")
	private String pointX;

	@Column(name = "point_y", columnDefinition = "varchar(15) default 0")
	private String pointY;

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

	public EliNemEmre() {
	}

	public EliNemEmre(Long seq, String rcvYmdHms, Double amt, Integer seqNo, String equpCd, String areaCdH, String aseqNo, String areaName, String company, String equpName, String areaCd, String lkInfoId, String ownerName, String pointX, String pointY, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		this.seq = seq;
		this.rcvYmdHms = rcvYmdHms;
		this.amt = amt;
		this.seqNo = seqNo;
		this.equpCd = equpCd;
		this.areaCdH = areaCdH;
		this.aseqNo = aseqNo;
		this.areaName = areaName;
		this.company = company;
		this.equpName = equpName;
		this.areaCd = areaCd;
		this.lkInfoId = lkInfoId;
		this.ownerName = ownerName;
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

	public String getRcvYmdHms() {
		return rcvYmdHms;
	}

	public void setRcvYmdHms(String rcvYmdHms) {
		this.rcvYmdHms = rcvYmdHms;
	}

	public Double getAmt() {
		return amt;
	}

	public void setAmt(Double amt) {
		this.amt = amt;
	}

	public Integer getSeqNo() {
		return seqNo;
	}

	public void setSeqNo(Integer seqNo) {
		this.seqNo = seqNo;
	}

	public String getEqupCd() {
		return equpCd;
	}

	public void setEqupCd(String equpCd) {
		this.equpCd = equpCd;
	}

	public String getAreaCdH() {
		return areaCdH;
	}

	public void setAreaCdH(String areaCdH) {
		this.areaCdH = areaCdH;
	}

	public String getAseqNo() {
		return aseqNo;
	}

	public void setAseqNo(String aseqNo) {
		this.aseqNo = aseqNo;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getEqupName() {
		return equpName;
	}

	public void setEqupName(String equpName) {
		this.equpName = equpName;
	}

	public String getAreaCd() {
		return areaCd;
	}

	public void setAreaCd(String areaCd) {
		this.areaCd = areaCd;
	}

	public String getLkInfoId() {
		return lkInfoId;
	}

	public void setLkInfoId(String lkInfoId) {
		this.lkInfoId = lkInfoId;
	}

	public String getOwnerName() {
		return ownerName;
	}

	public void setOwnerName(String ownerName) {
		this.ownerName = ownerName;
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
