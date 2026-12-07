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
@Table(name = "es_112_mtmda_recept_atch_temp")
public class Es112MtmdaReceptAtchTemp {

	@Transient
	public static String DEFAULT_ORDER_STRING = "atchTempId:desc";

	@Transient
	public static String DEFAULT_FILTER = "atchTempId,key,evtOcrNo,seqNo,fileId,imgUrl,imgTyCd,note,useClass,inserted,insertedId,insertedIp,updated,updatedId,updatedIp";
	
	@Id
//	@SequenceGenerator(name = "es_112_mtmda_recept_atch_temp_seq", sequenceName = "es_112_mtmda_recept_atch_temp_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "es_112_mtmda_recept_atch_temp_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "atch_temp_id")
	private Long atchTempId;

	@Column(name = "set_Key", unique = true)
	private String setKey;

	@Column(name = "evt_ocr_no", columnDefinition = "varchar(40)", unique = true)
//	private String evt_ocr_no;
	private String evtOcrNo;

	@Column(name = "seq_no", columnDefinition = "numeric(10)")
//	private Integer seq_no;
	private Integer seqNo;

	@Column(name = "file_id", columnDefinition = "varchar(40)", unique = true)
//	private String file_id;
	private String fileId;

	@Column(name = "img_url", columnDefinition = "varchar(200)", unique = true)
//	private String img_url;
	private String imgUrl;

	@Column(name = "imt_ty_cd", columnDefinition = "char(1)")
//	private Character img_ty_cd;
	private Character imgTyCd;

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

	public Es112MtmdaReceptAtchTemp() {
	}

	public Es112MtmdaReceptAtchTemp(Long atchTempId, String setKey, String evtOcrNo, Integer seqNo, String fileId, String imgUrl, Character imgTyCd, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp) {
		super();
		this.atchTempId = atchTempId;
		this.setKey = setKey;
		this.evtOcrNo = evtOcrNo;
		this.seqNo = seqNo;
		this.fileId = fileId;
		this.imgUrl = imgUrl;
		this.imgTyCd = imgTyCd;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.insertedId = insertedId;
		this.insertedIp = insertedIp;
		this.updated = updated;
		this.updatedId = updatedId;
		this.updatedIp = updatedIp;
	}

	public Long getAtchTempId() {
		return atchTempId;
	}

	public void setAtchTempId(Long atchTempId) {
		this.atchTempId = atchTempId;
	}

	public String getSetKey() {
		return setKey;
	}

	public void setSetKey(String setKey) {
		this.setKey = setKey;
	}

	public String getEvtOcrNo() {
		return evtOcrNo;
	}

	public void setEvtOcrNo(String evtOcrNo) {
		this.evtOcrNo = evtOcrNo;
	}

	public Integer getSeqNo() {
		return seqNo;
	}

	public void setSeqNo(Integer seqNo) {
		this.seqNo = seqNo;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getImgUrl() {
		return imgUrl;
	}

	public void setImgUrl(String imgUrl) {
		this.imgUrl = imgUrl;
	}

	public Character getImgTyCd() {
		return imgTyCd;
	}

	public void setImgTyCd(Character imgTyCd) {
		this.imgTyCd = imgTyCd;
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
		return "Es112MtmdaReceptAtchTemp [atchTempId=" + atchTempId + ", setKey=" + setKey + ", evtOcrNo=" + evtOcrNo + ", seqNo=" + seqNo + ", fileId=" + fileId + ", imgUrl=" + imgUrl + ", imgTyCd=" + imgTyCd + ", note=" + note + ", useClass=" + useClass + ", inserted=" + inserted + ", insertedId=" + insertedId + ", insertedIp=" + insertedIp + ", updated=" + updated + ", updatedId=" + updatedId + ", updatedIp=" + updatedIp + "]";
	}
	
	

	
}
