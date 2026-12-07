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
@Table(name = "mg")
public class Mg {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "mgId:desc";

	@Transient
	public static String DEFAULT_FILTER = "mgId,mgLoginYmdhms,mgOcId,mgOcYmdhms,mgStype,mgLatitude,mgLongitude,mgLoc,mgLocCd,mgRefId,mgName,mgPhone,mgBirth,mgGender,mgAddress,mgGname,mgGphone,mgImg,mgPinfo,mgEtc,mgSndId,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";
	
	@Id
//    @SequenceGenerator(name = "mg_id_seq_gen", sequenceName = "mg_id_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "mg_id_seq_gen")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mg_id")
    private Long mgId;

    @Column(name = "mg_login_ymdhms", length = 14)
    private String mgLoginYmdhms;

    @Column(name = "mg_oc_id", length = 40, nullable = false)
    private String mgOcId;

    @Column(name = "mg_oc_ymdhms", length = 16, nullable = false)
    private String mgOcYmdhms;

    @Column(name = "mg_stype", length = 40, nullable = false)
    private String mgStype;

    @Column(name = "mg_latitude", nullable = false)
    private Double mgLatitude;

    @Column(name = "mg_longitude")
    private Double mgLongitude;

    @Column(name = "mg_loc", length = 251, nullable = false)
    private String mgLoc;

    @Column(name = "mg_loc_cd", length = 10, nullable = false)
    private String mgLocCd;

    @Column(name = "mg_ref_id", length = 40)
    private String mgRefId;

    @Column(name = "mg_name", length = 10, nullable = false)
    private String mgName;

    @Column(name = "mg_phone", length = 14, nullable = false)
    private String mgPhone;

    @Column(name = "mg_birth", length = 10)
    private String mgBirth;

    @Column(name = "mg_gender", length = 5)
    private String mgGender;

    @Column(name = "mg_address", length = 251)
    private String mgAddress;

    @Column(name = "mg_gname", length = 10, nullable = false)
    private String mgGname;

    @Column(name = "mg_gphone", length = 14, nullable = false)
    private String mgGphone;

    @Column(name = "mg_img", columnDefinition = "TEXT")
    private String mgImg;

    @Column(name = "mg_pinfo", columnDefinition = "TEXT")
    private String mgPinfo;

    @Column(name = "mg_etc", columnDefinition = "TEXT")
    private String mgEtc;

    @Column(name = "mg_snd_id", length = 40, nullable = false)
    private String mgSndId;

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

	public Mg() {
	}

	public Mg(Long mgId, String mgLoginYmdhms, String mgOcId, String mgOcYmdhms, String mgStype, Double mgLatitude, Double mgLongitude, String mgLoc, String mgLocCd, String mgRefId, String mgName, String mgPhone, String mgBirth, String mgGender, String mgAddress, String mgGname, String mgGphone, String mgImg, String mgPinfo, String mgEtc, String mgSndId, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		this.mgId = mgId;
		this.mgLoginYmdhms = mgLoginYmdhms;
		this.mgOcId = mgOcId;
		this.mgOcYmdhms = mgOcYmdhms;
		this.mgStype = mgStype;
		this.mgLatitude = mgLatitude;
		this.mgLongitude = mgLongitude;
		this.mgLoc = mgLoc;
		this.mgLocCd = mgLocCd;
		this.mgRefId = mgRefId;
		this.mgName = mgName;
		this.mgPhone = mgPhone;
		this.mgBirth = mgBirth;
		this.mgGender = mgGender;
		this.mgAddress = mgAddress;
		this.mgGname = mgGname;
		this.mgGphone = mgGphone;
		this.mgImg = mgImg;
		this.mgPinfo = mgPinfo;
		this.mgEtc = mgEtc;
		this.mgSndId = mgSndId;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.insertedId = insertedId;
		this.insertedIp = insertedIp;
		this.updated = updated;
		this.updatedId = updatedId;
		this.updatedIp = updatedIp;
	}

	public Long getMgId() {
		return mgId;
	}

	public void setMgId(Long mgId) {
		this.mgId = mgId;
	}

	public String getMgLoginYmdhms() {
		return mgLoginYmdhms;
	}

	public void setMgLoginYmdhms(String mgLoginYmdhms) {
		this.mgLoginYmdhms = mgLoginYmdhms;
	}

	public String getMgOcId() {
		return mgOcId;
	}

	public void setMgOcId(String mgOcId) {
		this.mgOcId = mgOcId;
	}

	public String getMgOcYmdhms() {
		return mgOcYmdhms;
	}

	public void setMgOcYmdhms(String mgOcYmdhms) {
		this.mgOcYmdhms = mgOcYmdhms;
	}

	public String getMgStype() {
		return mgStype;
	}

	public void setMgStype(String mgStype) {
		this.mgStype = mgStype;
	}

	public Double getMgLatitude() {
		return mgLatitude;
	}

	public void setMgLatitude(Double mgLatitude) {
		this.mgLatitude = mgLatitude;
	}

	public Double getMgLongitude() {
		return mgLongitude;
	}

	public void setMgLongitude(Double mgLongitude) {
		this.mgLongitude = mgLongitude;
	}

	public String getMgLoc() {
		return mgLoc;
	}

	public void setMgLoc(String mgLoc) {
		this.mgLoc = mgLoc;
	}

	public String getMgLocCd() {
		return mgLocCd;
	}

	public void setMgLocCd(String mgLocCd) {
		this.mgLocCd = mgLocCd;
	}

	public String getMgRefId() {
		return mgRefId;
	}

	public void setMgRefId(String mgRefId) {
		this.mgRefId = mgRefId;
	}

	public String getMgName() {
		return mgName;
	}

	public void setMgName(String mgName) {
		this.mgName = mgName;
	}

	public String getMgPhone() {
		return mgPhone;
	}

	public void setMgPhone(String mgPhone) {
		this.mgPhone = mgPhone;
	}

	public String getMgBirth() {
		return mgBirth;
	}

	public void setMgBirth(String mgBirth) {
		this.mgBirth = mgBirth;
	}

	public String getMgGender() {
		return mgGender;
	}

	public void setMgGender(String mgGender) {
		this.mgGender = mgGender;
	}

	public String getMgAddress() {
		return mgAddress;
	}

	public void setMgAddress(String mgAddress) {
		this.mgAddress = mgAddress;
	}

	public String getMgGname() {
		return mgGname;
	}

	public void setMgGname(String mgGname) {
		this.mgGname = mgGname;
	}

	public String getMgGphone() {
		return mgGphone;
	}

	public void setMgGphone(String mgGphone) {
		this.mgGphone = mgGphone;
	}

	public String getMgImg() {
		return mgImg;
	}

	public void setMgImg(String mgImg) {
		this.mgImg = mgImg;
	}

	public String getMgPinfo() {
		return mgPinfo;
	}

	public void setMgPinfo(String mgPinfo) {
		this.mgPinfo = mgPinfo;
	}

	public String getMgEtc() {
		return mgEtc;
	}

	public void setMgEtc(String mgEtc) {
		this.mgEtc = mgEtc;
	}

	public String getMgSndId() {
		return mgSndId;
	}

	public void setMgSndId(String mgSndId) {
		this.mgSndId = mgSndId;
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
