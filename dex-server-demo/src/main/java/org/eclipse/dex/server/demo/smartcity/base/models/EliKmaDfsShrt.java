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
@Table(name = "eli_kma_dfs_shrt")
public class EliKmaDfsShrt {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,loc,pointX,pointY,lkInfoId,fcYmdhm,seqNo,rcvYmdHms,rain1,rain2,rain3,rain4,rain5,tem1,tem2,tem3,tem4,tem5,wad1,wad2,wad3,wad4,wad5,hum1,hum2,hum3,hum4,hum5,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	
	@Id
//    @SequenceGenerator(name = "eli_kma_dfs_shrt_seq", sequenceName = "eli_kma_dfs_shrt_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "eli_kma_dfs_shrt_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

    @Column(name = "loc", columnDefinition = "varchar(251)")
    private String loc;

    @Column(name = "point_x", columnDefinition = "varchar(15) default 0")
    private String pointX ;

    @Column(name = "point_y", columnDefinition = "varchar(15) default 0")
    private String pointY;

    @Column(name = "lk_info_id", columnDefinition = "varchar(80)", nullable = false)
    private String lkInfoId;

    @Column(name = "fc_ymdhm", columnDefinition = "varchar(12)")
    private String fcYmdhm;

    @Column(name = "seq_no", columnDefinition = "numeric(8)", nullable = false)
    private Integer seqNo;

    @Column(name = "rcv_ymd_hms", columnDefinition = "varchar(14)", nullable = false)
    private String rcvYmdHms;

    @Column(name = "rain_1", columnDefinition = "varchar(40)")
    private String rain1;

    @Column(name = "rain_2", columnDefinition = "varchar(40)")
    private String rain2;

    @Column(name = "rain_3", columnDefinition = "varchar(40)")
    private String rain3;

    @Column(name = "rain_4", columnDefinition = "varchar(40)")
    private String rain4;

    @Column(name = "rain_5", columnDefinition = "varchar(40)")
    private String rain5;

    @Column(name = "tem_1", columnDefinition = "varchar(40)")
    private String tem1;

    @Column(name = "tem_2", columnDefinition = "varchar(40)")
    private String tem2;

    @Column(name = "tem_3", columnDefinition = "varchar(40)")
    private String tem3;

    @Column(name = "tem_4", columnDefinition = "varchar(40)")
    private String tem4;

    @Column(name = "tem_5", columnDefinition = "varchar(40)")
    private String tem5;

    @Column(name = "wad_1", columnDefinition = "varchar(40)")
    private String wad1;

    @Column(name = "wad_2", columnDefinition = "varchar(40)")
    private String wad2;

    @Column(name = "wad_3", columnDefinition = "varchar(40)")
    private String wad3;

    @Column(name = "wad_4", columnDefinition = "varchar(40)")
    private String wad4;

    @Column(name = "wad_5", columnDefinition = "varchar(40)")
    private String wad5;

    @Column(name = "hum_1", columnDefinition = "varchar(40)")
    private String hum1;

    @Column(name = "hum_2", columnDefinition = "varchar(40)")
    private String hum2;

    @Column(name = "hum_3", columnDefinition = "varchar(40)")
    private String hum3;

    @Column(name = "hum_4", columnDefinition = "varchar(40)")
    private String hum4;

    @Column(name = "hum_5", columnDefinition = "varchar(40)")
    private String hum5;
    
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
    
	public EliKmaDfsShrt() {
	}

	public EliKmaDfsShrt(Long seq, String loc, String pointX, String pointY, String lkInfoId, String fcYmdhm, Integer seqNo, String rcvYmdHms, String rain1, String rain2, String rain3, String rain4, String rain5, String tem1, String tem2, String tem3, String tem4, String tem5, String wad1, String wad2, String wad3, String wad4, String wad5, String hum1, String hum2, String hum3, String hum4, String hum5, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp,
			Date updated, Long updatedId, String updatedIp) {
		this.seq = seq;
		this.loc = loc;
		this.pointX = pointX;
		this.pointY = pointY;
		this.lkInfoId = lkInfoId;
		this.fcYmdhm = fcYmdhm;
		this.seqNo = seqNo;
		this.rcvYmdHms = rcvYmdHms;
		this.rain1 = rain1;
		this.rain2 = rain2;
		this.rain3 = rain3;
		this.rain4 = rain4;
		this.rain5 = rain5;
		this.tem1 = tem1;
		this.tem2 = tem2;
		this.tem3 = tem3;
		this.tem4 = tem4;
		this.tem5 = tem5;
		this.wad1 = wad1;
		this.wad2 = wad2;
		this.wad3 = wad3;
		this.wad4 = wad4;
		this.wad5 = wad5;
		this.hum1 = hum1;
		this.hum2 = hum2;
		this.hum3 = hum3;
		this.hum4 = hum4;
		this.hum5 = hum5;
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

	public String getLoc() {
		return loc;
	}

	public void setLoc(String loc) {
		this.loc = loc;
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

	public String getLkInfoId() {
		return lkInfoId;
	}

	public void setLkInfoId(String lkInfoId) {
		this.lkInfoId = lkInfoId;
	}

	public String getFcYmdhm() {
		return fcYmdhm;
	}

	public void setFcYmdhm(String fcYmdhm) {
		this.fcYmdhm = fcYmdhm;
	}

	public Integer getSeqNo() {
		return seqNo;
	}

	public void setSeqNo(Integer seqNo) {
		this.seqNo = seqNo;
	}

	public String getRcvYmdHms() {
		return rcvYmdHms;
	}

	public void setRcvYmdHms(String rcvYmdHms) {
		this.rcvYmdHms = rcvYmdHms;
	}

	public String getRain1() {
		return rain1;
	}

	public void setRain1(String rain1) {
		this.rain1 = rain1;
	}

	public String getRain2() {
		return rain2;
	}

	public void setRain2(String rain2) {
		this.rain2 = rain2;
	}

	public String getRain3() {
		return rain3;
	}

	public void setRain3(String rain3) {
		this.rain3 = rain3;
	}

	public String getRain4() {
		return rain4;
	}

	public void setRain4(String rain4) {
		this.rain4 = rain4;
	}

	public String getRain5() {
		return rain5;
	}

	public void setRain5(String rain5) {
		this.rain5 = rain5;
	}

	public String getTem1() {
		return tem1;
	}

	public void setTem1(String tem1) {
		this.tem1 = tem1;
	}

	public String getTem2() {
		return tem2;
	}

	public void setTem2(String tem2) {
		this.tem2 = tem2;
	}

	public String getTem3() {
		return tem3;
	}

	public void setTem3(String tem3) {
		this.tem3 = tem3;
	}

	public String getTem4() {
		return tem4;
	}

	public void setTem4(String tem4) {
		this.tem4 = tem4;
	}

	public String getTem5() {
		return tem5;
	}

	public void setTem5(String tem5) {
		this.tem5 = tem5;
	}

	public String getWad1() {
		return wad1;
	}

	public void setWad1(String wad1) {
		this.wad1 = wad1;
	}

	public String getWad2() {
		return wad2;
	}

	public void setWad2(String wad2) {
		this.wad2 = wad2;
	}

	public String getWad3() {
		return wad3;
	}

	public void setWad3(String wad3) {
		this.wad3 = wad3;
	}

	public String getWad4() {
		return wad4;
	}

	public void setWad4(String wad4) {
		this.wad4 = wad4;
	}

	public String getWad5() {
		return wad5;
	}

	public void setWad5(String wad5) {
		this.wad5 = wad5;
	}

	public String getHum1() {
		return hum1;
	}

	public void setHum1(String hum1) {
		this.hum1 = hum1;
	}

	public String getHum2() {
		return hum2;
	}

	public void setHum2(String hum2) {
		this.hum2 = hum2;
	}

	public String getHum3() {
		return hum3;
	}

	public void setHum3(String hum3) {
		this.hum3 = hum3;
	}

	public String getHum4() {
		return hum4;
	}

	public void setHum4(String hum4) {
		this.hum4 = hum4;
	}

	public String getHum5() {
		return hum5;
	}

	public void setHum5(String hum5) {
		this.hum5 = hum5;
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
