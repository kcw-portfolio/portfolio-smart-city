package org.eclipse.dex.server.demo.db.models;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name="Firmware")
public class Firmware implements Serializable{
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "inserted:desc";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,packageFile[key,name,size,type,downloaded],version,inserted";		

	@Id
//    @SequenceGenerator(name = "Firmwares_seq", sequenceName = "Firmwares_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "Firmwares_seq")   
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;
	
	// @OneToOne non-primary key issue
	@JsonProperty("packageFile")
	@OneToOne(fetch = FetchType.EAGER, optional = false, cascade = CascadeType.ALL)
//	@Cascade(CascadeType.SAVE_UPDATE)
	@JoinColumn(name="file_key", referencedColumnName = "setKey", nullable = false)
	private IntegratedFile packageFile;		   

	@Column(length=20)
	private String version;
	
//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;
	
	
	public Firmware() {
		Date now = new Date();
		this.inserted = now;			
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}	

	public IntegratedFile getPackageFile() {
		return packageFile;
	}

	public void setPackageFile(IntegratedFile packageFile) {
		this.packageFile = packageFile;
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}	
	
}
