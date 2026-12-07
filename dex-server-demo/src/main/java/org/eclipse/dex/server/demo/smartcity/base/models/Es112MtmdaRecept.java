package org.eclipse.dex.server.demo.smartcity.base.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "es_112_mtmda_recept")
public class Es112MtmdaRecept {

	@Transient
	public static String DEFAULT_ORDER_STRING = "receptId:desc";

	@Transient
	public static String DEFAULT_FILTER = "receptId,evtOcrNo,receptYmd,mtmdaOrcsTyCd,mtmdaOrcsState,title,imgStartYmdHms,imgEndYmdHms,pointX,pointY,adresNm,conts,receptPrcsYn,receptPrcsYmdHms,fileIdReturnYmdHms,retYmdHms1,retYmdHms2,rgsDate,receptNm,recvNo,updDate,imageSet,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";

	@Id
	//	@SequenceGenerator(name = "es_112_mtmda_recept_seq", sequenceName = "es_112_mtmda_recept_seq", allocationSize = 1)
	//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "es_112_mtmda_recept_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "recept_id")
	private Long receptId;

	@Column(name = "evt_ocr_no", columnDefinition = "varchar(40)", unique = true)
	//	private String evt_ocr_no;
	private String evtOcrNo;

	@Column(name = "recept_ymd", columnDefinition = "varchar(8)")
	//	private String recept_ymd;
	private String receptYmd;

	@Column(name = "mtmda_prcs_ty_cd", columnDefinition = "varchar(40)")
	//	private String mtmda_prcs_ty_cd;
	private String mtmdaPrcsTyCd;

	@Column(name = "mtmda_prcs_state", columnDefinition = "varchar(40)")
	//	private String mtmda_prcs_state;
	private String mtmdaPrcsState;

	@Column(name = "title", columnDefinition = "varchar(100)")
	private String title;

	@Column(name = "img_start_ymd_hms", columnDefinition = "varchar(20)")
	//	private String img_start_ymd_hms;
	private String imgStartYmdHms;

	@Column(name = "img_end_ymd_hms", columnDefinition = "varchar(20)")
	//	private String img_end_ymd_hms;
	private String imgEndYmdHms;

	@Column(name = "point_x", columnDefinition = "numeric(22,6)")
	//	private Double point_x;
	private Double pointX;

	@Column(name = "point_y", columnDefinition = "numeric(22,6)")
	//	private Double point_y;
	private Double pointY;

	@Column(name = "adres_nm", columnDefinition = "varchar(600)")
	//	private String adres_nm;
	private String adresNm;

	@Column(name = "conts", columnDefinition = "varchar(1000)")
	private String conts;

	@Column(name = "recept_prcs_yn", columnDefinition = "char(1)")
	//	private Character recept_prcs_yn;
	private Character receptPrcsYn;

	@Column(name = "recept_prcs_ymd_hms", columnDefinition = "varchar(14)")
	//	private String recept_prcs_ymd_hms;
	private String receptPrcsYmdHms;

	@Column(name = "file_id_return_ymd_hms", columnDefinition = "varchar(14)")
	//	private String file_id_return_ymd_hms;
	private String fileIdReturnYmdHms;

	@Column(name = "ret_ymd_hms_1", columnDefinition = "varchar(14)")
	private String retYmdHms1;

	@Column(name = "ret_ymd_hms_2", columnDefinition = "varchar(14)")
	private String retYmdHms2;

	@Column(name = "rgs_date", columnDefinition = "date"/* , columnDefinition = "date(8)" */)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN4, timezone = JsonFormatUtil.TIMEZONE)
	//	private Date rgs_date;
	private Date rgsDate;

	@Column(name = "recept_nm", columnDefinition = "varchar(100)")
	//	private String recept_nm;
	private String receptNm;

	@Column(name = "recept_telno", columnDefinition = "varchar(14)")
	//	private String recept_telno;
	private String receptTelno;

	@Column(name = "recv_no", columnDefinition = "varchar(40)")
	//	private String recv_no;
	private String recvNo;

	@Column(name = "upd_date", columnDefinition = "date")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN4, timezone = JsonFormatUtil.TIMEZONE)
	//	private Date upd_date;
	private Date updDate;

	@OneToMany(fetch = FetchType.EAGER, mappedBy = "es112MtmdaRecept")
	@OrderBy("atchId asc")
	private List<Es112MtmdaReceptAtch> imageSet = new ArrayList<Es112MtmdaReceptAtch>();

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

	public Es112MtmdaRecept() {
	}

	public String getRetYmdHms1() {
		return retYmdHms1;
	}

	public void setRetYmdHms1(String retYmdHms1) {
		this.retYmdHms1 = retYmdHms1;
	}

	public String getRetYmdHms2() {
		return retYmdHms2;
	}

	public void setRetYmdHms2(String retYmdHms2) {
		this.retYmdHms2 = retYmdHms2;
	}

	public Long getReceptId() {
		return receptId;
	}

	public void setReceptId(Long receptId) {
		this.receptId = receptId;
	}

	public String getEvtOcrNo() {
		return evtOcrNo;
	}

	public void setEvtOcrNo(String evtOcrNo) {
		this.evtOcrNo = evtOcrNo;
	}

	public String getReceptYmd() {
		return receptYmd;
	}

	public void setReceptYmd(String receptYmd) {
		this.receptYmd = receptYmd;
	}

	public String getMtmdaPrcsTyCd() {
		return mtmdaPrcsTyCd;
	}

	public void setMtmdaPrcsTyCd(String mtmdaPrcsTyCd) {
		this.mtmdaPrcsTyCd = mtmdaPrcsTyCd;
	}

	public String getMtmdaPrcsState() {
		return mtmdaPrcsState;
	}

	public void setMtmdaPrcsState(String mtmdaPrcsState) {
		this.mtmdaPrcsState = mtmdaPrcsState;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getImgStartYmdHms() {
		return imgStartYmdHms;
	}

	public void setImgStartYmdHms(String imgStartYmdHms) {
		this.imgStartYmdHms = imgStartYmdHms;
	}

	public String getImgEndYmdHms() {
		return imgEndYmdHms;
	}

	public void setImgEndYmdHms(String imgEndYmdHms) {
		this.imgEndYmdHms = imgEndYmdHms;
	}

	public Double getPointX() {
		return pointX;
	}

	public void setPointX(Double pointX) {
		this.pointX = pointX;
	}

	public Double getPointY() {
		return pointY;
	}

	public void setPointY(Double pointY) {
		this.pointY = pointY;
	}

	public String getAdresNm() {
		return adresNm;
	}

	public void setAdresNm(String adresNm) {
		this.adresNm = adresNm;
	}

	public String getConts() {
		return conts;
	}

	public void setConts(String conts) {
		this.conts = conts;
	}

	public Character getReceptPrcsYn() {
		return receptPrcsYn;
	}

	public void setReceptPrcsYn(Character receptPrcsYn) {
		this.receptPrcsYn = receptPrcsYn;
	}

	public String getReceptPrcsYmdHms() {
		return receptPrcsYmdHms;
	}

	public void setReceptPrcsYmdHms(String receptPrcsYmdHms) {
		this.receptPrcsYmdHms = receptPrcsYmdHms;
	}

	public String getFileIdReturnYmdHms() {
		return fileIdReturnYmdHms;
	}

	public void setFileIdReturnYmdHms(String fileIdReturnYmdHms) {
		this.fileIdReturnYmdHms = fileIdReturnYmdHms;
	}

	public Date getRgsDate() {
		return rgsDate;
	}

	public void setRgsDate(Date rgsDate) {
		this.rgsDate = rgsDate;
	}

	public String getReceptNm() {
		return receptNm;
	}

	public void setReceptNm(String receptNm) {
		this.receptNm = receptNm;
	}

	public String getReceptTelno() {
		return receptTelno;
	}

	public void setReceptTelno(String receptTelno) {
		this.receptTelno = receptTelno;
	}

	public String getRecvNo() {
		return recvNo;
	}

	public void setRecvNo(String recvNo) {
		this.recvNo = recvNo;
	}

	public Date getUpdDate() {
		return updDate;
	}

	public void setUpdDate(Date updDate) {
		this.updDate = updDate;
	}

	public List<Es112MtmdaReceptAtch> getImageSet() {
		return imageSet;
	}

	public void setImageSet(List<Es112MtmdaReceptAtch> imageSet) {
		this.imageSet = imageSet;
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
		return "Es112MtmdaRecept [receptId=" + receptId + ", evtOcrNo=" + evtOcrNo + ", receptYmd=" + receptYmd + ", mtmdaPrcsTyCd=" + mtmdaPrcsTyCd + ", mtmdaPrcsState=" + mtmdaPrcsState + ", title=" + title + ", imgStartYmdHms=" + imgStartYmdHms + ", imgEndYmdHms=" + imgEndYmdHms + ", pointX=" + pointX + ", pointY=" + pointY + ", adresNm=" + adresNm + ", conts=" + conts + ", receptPrcsYn=" + receptPrcsYn + ", receptPrcsYmdHms=" + receptPrcsYmdHms + ", fileIdReturnYmdHms=" + fileIdReturnYmdHms
				+ ", retYmdHms1=" + retYmdHms1 + ", retYmdHms2=" + retYmdHms2 + ", rgsDate=" + rgsDate + ", receptNm=" + receptNm + ", receptTelno=" + receptTelno + ", recvNo=" + recvNo + ", updDate=" + updDate + ", imageSet=" + imageSet + ", note=" + note + ", useClass=" + useClass + ", inserted=" + inserted + ", insertedId=" + insertedId + ", insertedIp=" + insertedIp + ", updated=" + updated + ", updatedId=" + updatedId + ", updatedIp=" + updatedIp + "]";
	}

}
