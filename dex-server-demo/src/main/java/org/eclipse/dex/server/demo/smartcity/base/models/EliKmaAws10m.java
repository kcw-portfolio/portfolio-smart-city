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
@Table(name = "eli_kma_aws_10m")
public class EliKmaAws10m {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,lkInfoId,rcvYmdHms,seqNo,obsvtYmdhm,pointX,pointY,loc,obsvtAddr,awsLvlTp,awsLvl,wind,ws,ta,qtyDay,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	@Id
//	@SequenceGenerator(name = "eli_kma_aws_10m_seq", sequenceName = "eli_kma_aws_10m_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "eli_kma_aws_10m_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column(name = "lk_info_id", columnDefinition = "varchar(80)", nullable = false)
	private String lkInfoId;

	@Column(name = "rcv_ymd_hms", columnDefinition = "varchar(14)", nullable = false)
	private String rcvYmdHms;

	@Column(name = "seq_no", columnDefinition = "numeric(8)", nullable = false)
	private Integer seqNo;

	@Column(name = "obsvt_ymdhm", columnDefinition = "varchar(12)")
	private String obsvtYmdhm;

	@Column(name = "point_x", columnDefinition = "varchar(15) default 0")
	private String pointX;

	@Column(name = "point_y", columnDefinition = "varchar(15) default 0")
	private String pointY;

	@Column(name = "loc", columnDefinition = "varchar(251)")
	private String loc;

	@Column(name = "obsvt_addr", columnDefinition = "varchar(251)")
	private String obsvtAddr;

	@Column(name = "aws_lvl_tp", columnDefinition = "varchar(40)")
	private String awsLvlTp;

	@Column(name = "aws_lvl", columnDefinition = "varchar(40)")
	private String awsLvl;

	@Column(name = "wind", columnDefinition = "varchar(40)")
	private String wind;

	@Column(name = "ws", columnDefinition = "numeric(15,2) default 0")
	private Double ws;

	@Column(name = "ta", columnDefinition = "numeric(15,2) default 0")
	private Double ta;

	@Column(name = "qty_day", columnDefinition = "numeric(15,2) default 0")
	private Double qtyDay;
	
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

	public EliKmaAws10m() {
	}

	public EliKmaAws10m(Long seq, String lkInfoId, String rcvYmdHms, Integer seqNo, String obsvtYmdhm, String pointX, String pointY, String loc, String obsvtAddr, String awsLvlTp, String awsLvl, String wind, Double ws, Double ta, Double qtyDay, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		this.seq = seq;
		this.lkInfoId = lkInfoId;
		this.rcvYmdHms = rcvYmdHms;
		this.seqNo = seqNo;
		this.obsvtYmdhm = obsvtYmdhm;
		this.pointX = pointX;
		this.pointY = pointY;
		this.loc = loc;
		this.obsvtAddr = obsvtAddr;
		this.awsLvlTp = awsLvlTp;
		this.awsLvl = awsLvl;
		this.wind = wind;
		this.ws = ws;
		this.ta = ta;
		this.qtyDay = qtyDay;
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

	public String getObsvtYmdhm() {
		return obsvtYmdhm;
	}

	public void setObsvtYmdhm(String obsvtYmdhm) {
		this.obsvtYmdhm = obsvtYmdhm;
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

	public String getLoc() {
		return loc;
	}

	public void setLoc(String loc) {
		this.loc = loc;
	}

	public String getObsvtAddr() {
		return obsvtAddr;
	}

	public void setObsvtAddr(String obsvtAddr) {
		this.obsvtAddr = obsvtAddr;
	}

	public String getAwsLvlTp() {
		return awsLvlTp;
	}

	public void setAwsLvlTp(String awsLvlTp) {
		this.awsLvlTp = awsLvlTp;
	}

	public String getAwsLvl() {
		return awsLvl;
	}

	public void setAwsLvl(String awsLvl) {
		this.awsLvl = awsLvl;
	}

	public String getWind() {
		return wind;
	}

	public void setWind(String wind) {
		this.wind = wind;
	}

	public Double getWs() {
		return ws;
	}

	public void setWs(Double ws) {
		this.ws = ws;
	}

	public Double getTa() {
		return ta;
	}

	public void setTa(Double ta) {
		this.ta = ta;
	}

	public Double getQtyDay() {
		return qtyDay;
	}

	public void setQtyDay(Double qtyDay) {
		this.qtyDay = qtyDay;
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
