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
@Table(name = "eli_khc_acc")
public class EliKhcAcc {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,lkInfoId,rcvYmdHms,seqNo,endYn,loc,ymdhm,updn,stat,pointX,pointY,gId,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";
	
    @Id
//    @SequenceGenerator(name = "eli_khc_acc_seq", sequenceName = "eli_khc_acc_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "eli_khc_acc_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

    @Column(name = "lk_info_id", columnDefinition = "varchar(80)", nullable = false)
    private String lkInfoId;

    @Column(name = "rcv_ymd_hms", columnDefinition = "varchar(14)", nullable = false)
    private String rcvYmdHms;

    @Column(name = "seq_no", columnDefinition = "numeric(8)", nullable = false)
    private Integer seqNo;

    @Column(name = "end_yn", columnDefinition = "char(1) default 'N'")
    private Character endYn;

    @Column(name = "loc", columnDefinition = "varchar(251)")
    private String loc;

    @Column(name = "ymdhm", columnDefinition = "varchar(12)")
    private String ymdhm;

    @Column(name = "updn", columnDefinition = "varchar(40)")
    private String updn;

    @Column(name = "stat", columnDefinition = "varchar(251)")
    private String stat;

    @Column(name = "point_x", columnDefinition = "varchar(15) default 0")
    private String pointX;

    @Column(name = "point_y", columnDefinition = "varchar(15) default 0")
    private String pointY;

    @Column(name = "g_id", columnDefinition = "varchar(20)")
    private String gId;
    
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
    
	public EliKhcAcc() {
	}

	public EliKhcAcc(Long seq, String lkInfoId, String rcvYmdHms, Integer seqNo, Character endYn, String loc, String ymdhm, String updn, String stat, String pointX, String pointY, String gId, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		super();
		this.seq = seq;
		this.lkInfoId = lkInfoId;
		this.rcvYmdHms = rcvYmdHms;
		this.seqNo = seqNo;
		this.endYn = endYn;
		this.loc = loc;
		this.ymdhm = ymdhm;
		this.updn = updn;
		this.stat = stat;
		this.pointX = pointX;
		this.pointY = pointY;
		this.gId = gId;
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

	public Character getEndYn() {
		return endYn;
	}

	public void setEndYn(Character endYn) {
		this.endYn = endYn;
	}

	public String getLoc() {
		return loc;
	}

	public void setLoc(String loc) {
		this.loc = loc;
	}

	public String getYmdhm() {
		return ymdhm;
	}

	public void setYmdhm(String ymdhm) {
		this.ymdhm = ymdhm;
	}

	public String getUpdn() {
		return updn;
	}

	public void setUpdn(String updn) {
		this.updn = updn;
	}

	public String getStat() {
		return stat;
	}

	public void setStat(String stat) {
		this.stat = stat;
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

	public String getgId() {
		return gId;
	}

	public void setgId(String gId) {
		this.gId = gId;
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
