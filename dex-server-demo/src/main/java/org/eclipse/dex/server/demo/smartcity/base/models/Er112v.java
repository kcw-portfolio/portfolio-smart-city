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
@Table(name = "er112v")
public class Er112v {

	@Transient
	public static String DEFAULT_ORDER_STRING = "erId:desc";

	@Transient
	public static String DEFAULT_FILTER = "erId,erStatusPrCd,erStatusCd,erCaseNo,erCaseClass,erCaseType,erLatitude,erLongitude,erLoc,erLocCd,erOcYmdhms,erSndId,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	@Id
//	@SequenceGenerator(name = "er112v_id_seq_gen", sequenceName = "er112v_id_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "er112v_id_seq_gen")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "er_id")
	private Long erId;

	@Column(name = "er_status_pr_cd", length = 2)
	private Integer erStatusPrCd;

	@Column(name = "er_status_cd", length = 2)
	private Integer erStatusCd;

	@Column(name = "er_case_no", length = 40, nullable = false)
	private String erCaseNo;

	@Column(name = "er_case_class", length = 40, nullable = false)
	private String erCaseClass;

	@Column(name = "er_case_type", length = 40, nullable = false)
	private String erCaseType;

	@Column(name = "er_latitude", nullable = false)
	private Double erLatitude;

	@Column(name = "er_longitude", nullable = false)
	private Double erLongitude;

	@Column(name = "er_loc", length = 251, nullable = false)
	private String erLoc;

	@Column(name = "er_loc_cd", length = 10)
	private String erLocCd;

	@Column(name = "er_oc_ymdhms", length = 14, nullable = false)
	private String erOcYmdhms;

	@Column(name = "er_snd_id", length = 40, nullable = false)
	private String erSndId;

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

	public Er112v() {
	}

	public Er112v(Long erId, Integer erStatusPrCd, Integer erStatusCd, String erCaseNo, String erCaseClass,
			String erCaseType, Double erLatitude, Double erLongitude, String erLoc, String erLocCd, String erOcYmdhms,
			String erSndId, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp,
			Date updated, Long updatedId, String updatedIp) {
		super();
		this.erId = erId;
		this.erStatusPrCd = erStatusPrCd;
		this.erStatusCd = erStatusCd;
		this.erCaseNo = erCaseNo;
		this.erCaseClass = erCaseClass;
		this.erCaseType = erCaseType;
		this.erLatitude = erLatitude;
		this.erLongitude = erLongitude;
		this.erLoc = erLoc;
		this.erLocCd = erLocCd;
		this.erOcYmdhms = erOcYmdhms;
		this.erSndId = erSndId;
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

	public String getErCaseNo() {
		return erCaseNo;
	}

	public void setErCaseNo(String erCaseNo) {
		this.erCaseNo = erCaseNo;
	}

	public String getErCaseClass() {
		return erCaseClass;
	}

	public void setErCaseClass(String erCaseClass) {
		this.erCaseClass = erCaseClass;
	}

	public String getErCaseType() {
		return erCaseType;
	}

	public void setErCaseType(String erCaseType) {
		this.erCaseType = erCaseType;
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

	public String getErOcYmdhms() {
		return erOcYmdhms;
	}

	public void setErOcYmdhms(String erOcYmdhms) {
		this.erOcYmdhms = erOcYmdhms;
	}

	public String getErSndId() {
		return erSndId;
	}

	public void setErSndId(String erSndId) {
		this.erSndId = erSndId;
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
