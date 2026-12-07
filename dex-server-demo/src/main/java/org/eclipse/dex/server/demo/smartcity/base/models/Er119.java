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
@Table(name = "er119")
public class Er119 {

	@Transient
	public static String DEFAULT_ORDER_STRING = "erId:desc";

	@Transient
	public static String DEFAULT_FILTER = "erId,erSndNo,erSndId,erLoginYmdhms,erNo,erOcYmdhms,erPrYmdhms_1,erPrYmdhms_2,erPrYmdhms_3,erPrYmdhms_4,erStatusPrCd,erStatudCd,erTypeNm,erTypeDetailNm,erLatitude,erLongitude,erLoc,erLocCd,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	@Id
//	@SequenceGenerator(name = "er119_id_seq_gen", sequenceName = "er119_id_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "er119_id_seq_gen")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "er_id")
	private Long erId;

	@Column(name = "er_snd_no", length = 40)
	private String erSndNo;

	@Column(name = "er_snd_id", length = 40)
	private String erSndId;

	@Column(name = "er_login_ymdhms", length = 16)
	private String erLoginYmdhms;

	@Column(name = "er_no", length = 40)
	private String erNo;

	@Column(name = "er_oc_ymdhms", length = 16)
	private String erOcYmdhms;

	@Column(name = "er_pr_ymdhms_1", length = 14)
	private String erPrYmdhms_1;

	@Column(name = "er_pr_ymdhms_2", length = 14)
	private String erPrYmdhms_2;

	@Column(name = "er_pr_ymdhms_3", length = 14)
	private String erPrYmdhms_3;

	@Column(name = "er_pr_ymdhms_4", length = 14)
	private String erPrYmdhms_4;

	@Column(name = "er_status_pr_cd", length = 2, nullable = false)
	private Integer erStatusPrCd;

	@Column(name = "er_status_cd", length = 2, nullable = false)
	private Integer erStatusCd;

	@Column(name = "er_type_nm", length = 10)
	private String erTypeNm;

	@Column(name = "er_type_detail_nm", length = 40)
	private String erTypeDetailNm;

	@Column(name = "er_latitude")
	private Double erLatitude;

	@Column(name = "er_longitude")
	private Double erLongitude;

	@Column(name = "er_loc", length = 251)
	private String erLoc;

	@Column(name = "er_loc_cd", length = 10)
	private String erLocCd;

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

	public Er119() {
	}

	public Er119(Long erId, String erSndNo, String erSndId, String erLoginYmdhms, String erNo, String erOcYmdhms,
			String erPrYmdhms_1, String erPrYmdhms_2, String erPrYmdhms_3, String erPrYmdhms_4, Integer erStatusPrCd,
			Integer erStatusCd, String erTypeNm, String erTypeDetailNm, Double erLatitude, Double erLongitude,
			String erLoc, String erLocCd, String note, Integer useClass, Date inserted, Long insertedId,
			String insertedIp, Date updated, Long updatedId, String updatedIp) {
		super();
		this.erId = erId;
		this.erSndNo = erSndNo;
		this.erSndId = erSndId;
		this.erLoginYmdhms = erLoginYmdhms;
		this.erNo = erNo;
		this.erOcYmdhms = erOcYmdhms;
		this.erPrYmdhms_1 = erPrYmdhms_1;
		this.erPrYmdhms_2 = erPrYmdhms_2;
		this.erPrYmdhms_3 = erPrYmdhms_3;
		this.erPrYmdhms_4 = erPrYmdhms_4;
		this.erStatusPrCd = erStatusPrCd;
		this.erStatusCd = erStatusCd;
		this.erTypeNm = erTypeNm;
		this.erTypeDetailNm = erTypeDetailNm;
		this.erLatitude = erLatitude;
		this.erLongitude = erLongitude;
		this.erLoc = erLoc;
		this.erLocCd = erLocCd;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.insertedId = insertedId;
		this.insertedIp = insertedIp;
		this.updated = updated;
		this.updatedId = updatedId;
		this.updatedIp = updatedIp;
	}

	public Long getErId() {
		return erId;
	}

	public void setErId(Long erId) {
		this.erId = erId;
	}

	public String getErSndNo() {
		return erSndNo;
	}

	public void setErSndNo(String erSndNo) {
		this.erSndNo = erSndNo;
	}

	public String getErSndId() {
		return erSndId;
	}

	public void setErSndId(String erSndId) {
		this.erSndId = erSndId;
	}

	public String getErLoginYmdhms() {
		return erLoginYmdhms;
	}

	public void setErLoginYmdhms(String erLoginYmdhms) {
		this.erLoginYmdhms = erLoginYmdhms;
	}

	public String getErNo() {
		return erNo;
	}

	public void setErNo(String erNo) {
		this.erNo = erNo;
	}

	public String getErOcYmdhms() {
		return erOcYmdhms;
	}

	public void setErOcYmdhms(String erOcYmdhms) {
		this.erOcYmdhms = erOcYmdhms;
	}

	public String getErPrYmdhms_1() {
		return erPrYmdhms_1;
	}

	public void setErPrYmdhms_1(String erPrYmdhms_1) {
		this.erPrYmdhms_1 = erPrYmdhms_1;
	}

	public String getErPrYmdhms_2() {
		return erPrYmdhms_2;
	}

	public void setErPrYmdhms_2(String erPrYmdhms_2) {
		this.erPrYmdhms_2 = erPrYmdhms_2;
	}

	public String getErPrYmdhms_3() {
		return erPrYmdhms_3;
	}

	public void setErPrYmdhms_3(String erPrYmdhms_3) {
		this.erPrYmdhms_3 = erPrYmdhms_3;
	}

	public String getErPrYmdhms_4() {
		return erPrYmdhms_4;
	}

	public void setErPrYmdhms_4(String erPrYmdhms_4) {
		this.erPrYmdhms_4 = erPrYmdhms_4;
	}

	public Integer getErStatusPrCd() {
		return erStatusPrCd;
	}

	public void setErStatusPrCd(Integer erStatusPrCd) {
		this.erStatusPrCd = erStatusPrCd;
	}

	public Integer getErStatusCd() {
		return erStatusCd;
	}

	public void setErStatusCd(Integer erStatusCd) {
		this.erStatusCd = erStatusCd;
	}

	public String getErTypeNm() {
		return erTypeNm;
	}

	public void setErTypeNm(String erTypeNm) {
		this.erTypeNm = erTypeNm;
	}

	public String getErTypeDetailNm() {
		return erTypeDetailNm;
	}

	public void setErTypeDetailNm(String erTypeDetailNm) {
		this.erTypeDetailNm = erTypeDetailNm;
	}

	public Double getErLatitude() {
		return erLatitude;
	}

	public void setErLatitude(Double erLatitude) {
		this.erLatitude = erLatitude;
	}

	public Double getErLongitude() {
		return erLongitude;
	}

	public void setErLongitude(Double erLongitude) {
		this.erLongitude = erLongitude;
	}

	public String getErLoc() {
		return erLoc;
	}

	public void setErLoc(String erLoc) {
		this.erLoc = erLoc;
	}

	public String getErLocCd() {
		return erLocCd;
	}

	public void setErLocCd(String erLocCd) {
		this.erLocCd = erLocCd;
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

	@Override
	public String toString() {
		return "Er119 [erId=" + erId + ", erSndNo=" + erSndNo + ", erSndId=" + erSndId + ", erLoginYmdhms="
				+ erLoginYmdhms + ", erNo=" + erNo + ", erOcYmdhms=" + erOcYmdhms + ", erPrYmdhms_1=" + erPrYmdhms_1
				+ ", erPrYmdhms_2=" + erPrYmdhms_2 + ", erPrYmdhms_3=" + erPrYmdhms_3 + ", erPrYmdhms_4=" + erPrYmdhms_4
				+ ", erStatusPrCd=" + erStatusPrCd + ", erStatusCd=" + erStatusCd + ", erTypeNm=" + erTypeNm
				+ ", erTypeDetailNm=" + erTypeDetailNm + ", erLatitude=" + erLatitude + ", erLongitude=" + erLongitude
				+ ", erLoc=" + erLoc + ", erLocCd=" + erLocCd + ", note=" + note + ", useClass=" + useClass
				+ ", inserted=" + inserted + ", insertedId=" + insertedId + ", insertedIp=" + insertedIp + ", updated="
				+ updated + ", updatedId=" + updatedId + ", updatedIp=" + updatedIp + "]";
	}

}
