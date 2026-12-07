package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
public class Setting {
	@Id
//	@SequenceGenerator(name = "Setting_Seq", sequenceName = "Setting_Seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "Setting_Seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;
	
	@Column(nullable = false)
	private String classification;
	
	@Column(nullable = false)
	private String setKey;
	
	//예비
	private String attribute1;
	
	//예비
	private String attribute2;
		
	//예비
	private String attribute3;
	
	//예비
	private String attribute4;
	
	//예비
	private String attribute5;

	private String attribute6;
	
	private String attribute7;
	
	private String attribute8;
	
	private String attribute9;
	
	private String attribute10;

	private String note;
	
	@Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;	
	
//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;
	
	public Setting() {
	}
	
	public Setting(String classification, String setKey, 
		   String attribute1,String attribute2,String attribute3,String attribute4,String attribute5,
		   String attribute6,String attribute7,String attribute8,String attribute9,String attribute10,
		   String note) {
		this.classification = classification;
		this.setKey = setKey;
		this.attribute1 = attribute1;
		this.attribute2 = attribute2;
		this.attribute3 = attribute3;
		this.attribute4 = attribute4;
		this.attribute5 = attribute5;
		this.attribute6 = attribute6;
		this.attribute7 = attribute7;
		this.attribute8 = attribute8;
		this.attribute9 = attribute9;
		this.attribute10 = attribute10;
		this.note = note;
		this.useClass =1;
		Date now = new Date();
		this.inserted = now;
	}
	
	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public String getClassification() {
		return classification;
	}

	public void setClassification(String classification) {
		this.classification = classification;
	}

	public String getSetKey() {
		return setKey;
	}

	public void setSetKey(String setKey) {
		this.setKey = setKey;
	}

	public String getAttribute1() {
		return attribute1;
	}

	public void setAttribute1(String attribute1) {
		this.attribute1 = attribute1;
	}

	public String getAttribute2() {
		return attribute2;
	}

	public void setAttribute2(String attribute2) {
		this.attribute2 = attribute2;
	}

	public String getAttribute3() {
		return attribute3;
	}

	public void setAttribute3(String attribute3) {
		this.attribute3 = attribute3;
	}

	public String getAttribute4() {
		return attribute4;
	}

	public void setAttribute4(String attribute4) {
		this.attribute4 = attribute4;
	}

	public String getAttribute5() {
		return attribute5;
	}

	public void setAttribute5(String attribute5) {
		this.attribute5 = attribute5;
	}

	public String getAttribute6() {
		return attribute6;
	}

	public void setAttribute6(String attribute6) {
		this.attribute6 = attribute6;
	}

	public String getAttribute7() {
		return attribute7;
	}

	public void setAttribute7(String attribute7) {
		this.attribute7 = attribute7;
	}

	public String getAttribute8() {
		return attribute8;
	}

	public void setAttribute8(String attribute8) {
		this.attribute8 = attribute8;
	}

	public String getAttribute9() {
		return attribute9;
	}

	public void setAttribute9(String attribute9) {
		this.attribute9 = attribute9;
	}

	public String getAttribute10() {
		return attribute10;
	}

	public void setAttribute10(String attribute10) {
		this.attribute10 = attribute10;
	}

	
	public Integer getUseClass() {
		return useClass;
	}

	public void setUseClass(Integer useClass) {
		this.useClass = useClass;
	}
	
	
	

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}
	
	

	@Override
	public String toString() {
		return "Setting [seq=" + seq + ", classification=" + classification + ", setKey=" + setKey + ", attribute1="
				+ attribute1 + ", attribute2=" + attribute2 + ", attribute3=" + attribute3 + ", attribute4="
				+ attribute4 + ", attribute5=" + attribute5 + ", attribute6=" + attribute6 + ", attribute7="
				+ attribute7 + ", attribute8=" + attribute8 + ", attribute9=" + attribute9 + ", attribute10="
				+ attribute10 + ", note=" + note + ", useClass=" + useClass + ", inserted=" + inserted + ", updated="
				+ updated + "]";
	}

	public void update (Setting setting) {
		
		this.setAttribute1(setting.getAttribute1());
		this.setAttribute2(setting.getAttribute2());
		this.setAttribute3(setting.getAttribute3());
		this.setAttribute4(setting.getAttribute4());
		this.setAttribute5(setting.getAttribute5());
		this.setAttribute6(setting.getAttribute6());
		this.setAttribute7(setting.getAttribute7());
		this.setAttribute8(setting.getAttribute8());
		this.setAttribute9(setting.getAttribute9());
		this.setAttribute10(setting.getAttribute10());		
		this.setNote(setting.getNote());
		this.setClassification(setting.getClassification());
		this.setSetKey(setting.getSetKey());
		this.setUseClass(setting.getUseClass());
		Date now = new Date();
		this.updated = now;
		
	}
}

