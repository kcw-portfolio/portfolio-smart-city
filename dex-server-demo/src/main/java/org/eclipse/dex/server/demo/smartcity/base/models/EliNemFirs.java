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
@Table(name = "eli_nem_firs")
public class EliNemFirs {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,lkInfoId,rcvYmdHms,seqNo,firsId,firsNm,areaCd,areaAddr,cdGis,tel,fax,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";
	
	@Id
//    @SequenceGenerator(name = "eli_nem_firs_seq_seq", sequenceName = "eli_nem_firs_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "eli_nem_firs_seq_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

    @Column(name = "lk_info_id", columnDefinition = "varchar(80)", nullable = false)
    private String lkInfoId;

    @Column(name = "rcv_ymd_hms", columnDefinition = "varchar(14)", nullable = false)
    private String rcvYmdHms;

    @Column(name = "seq_no", columnDefinition = "numeric(8)", nullable = false)
    private Long seqNo;

    @Column(name = "firs_id", columnDefinition = "varchar(40)")
    private String firsId;

    @Column(name = "firs_nm", columnDefinition = "varchar(170)")
    private String firsNm;

    @Column(name = "area_cd", columnDefinition = "varchar(40)")
    private String areaCd;

    @Column(name = "area_addr", columnDefinition = "varchar(170)")
    private String areaAddr;

    @Column(name = "cd_gis", columnDefinition = "varchar(40)")
    private String cdGis;

    @Column(name = "tel", columnDefinition = "varchar(40)")
    private String tel;

    @Column(name = "fax", columnDefinition = "varchar(40)")
    private String fax;
    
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

	public EliNemFirs() {
	}

	public EliNemFirs(Long seq, String lkInfoId, String rcvYmdHms, Long seqNo, String firsId, String firsNm, String areaCd, String areaAddr, String cdGis, String tel, String fax, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		this.seq = seq;
		this.lkInfoId = lkInfoId;
		this.rcvYmdHms = rcvYmdHms;
		this.seqNo = seqNo;
		this.firsId = firsId;
		this.firsNm = firsNm;
		this.areaCd = areaCd;
		this.areaAddr = areaAddr;
		this.cdGis = cdGis;
		this.tel = tel;
		this.fax = fax;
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

	public String getFirsId() {
		return firsId;
	}

	public void setFirsId(String firsId) {
		this.firsId = firsId;
	}

	public String getFirsNm() {
		return firsNm;
	}

	public void setFirsNm(String firsNm) {
		this.firsNm = firsNm;
	}

	public String getAreaCd() {
		return areaCd;
	}

	public void setAreaCd(String areaCd) {
		this.areaCd = areaCd;
	}

	public String getAreaAddr() {
		return areaAddr;
	}

	public void setAreaAddr(String areaAddr) {
		this.areaAddr = areaAddr;
	}

	public String getCdGis() {
		return cdGis;
	}

	public void setCdGis(String cdGis) {
		this.cdGis = cdGis;
	}

	public String getTel() {
		return tel;
	}

	public void setTel(String tel) {
		this.tel = tel;
	}

	public String getFax() {
		return fax;
	}

	public void setFax(String fax) {
		this.fax = fax;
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
