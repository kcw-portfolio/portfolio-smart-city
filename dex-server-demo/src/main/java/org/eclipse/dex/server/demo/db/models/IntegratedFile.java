package org.eclipse.dex.server.demo.db.models;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name="file")
public class IntegratedFile implements Serializable {

	//기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "inserted:desc";
	
	@Transient
	public static String DEFAULT_FILTER = "name,size,type,key,downloaded";			

    @Id	
	private String setKey; //uuid	
	
	private String id;	//fileDate+_+key(uuid)
    
	@JsonProperty("name")
    @Column(name = "file_name")
    private String name;    
	
    @Column(name = "file_ext")
    private String fileExt;    
    
    @Column(name = "file_full_path")
    private String fileFullPath;
    
    @JsonProperty("type")
    @Column(name = "mime_type")
    private String mimeType;           
  
    @Column(name = "file_date")
    private String fileDate;    
    
    @Column(name = "param_name")
    private String paramName;    
    
    @JsonProperty("size")
    @Column(name = "file_size")
    private Integer fileSize;   
   
    private String note;
    
    @Transient
    @JsonProperty
    private long downloaded ;
	
	@Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;

//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;	

		
	@JsonBackReference("files")
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
   	@JoinColumns({
   		@JoinColumn(name = "hierarchy_item_seq", nullable = true, referencedColumnName="seq")
   	})
   	private HierarchyItem domain;
	
	
	@JsonIgnore
	@OneToOne(mappedBy = "packageFile", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)	
//	@JoinColumn(name = "firmware_seq", nullable = true, referencedColumnName = "seq")
	private Firmware firmware;


	public IntegratedFile() {
		Date now = new Date();
		this.inserted = now;	
		this.useClass = 1;
	}
	
	public IntegratedFile(String setKey) {
		this.setKey = setKey;
	}
	
	public IntegratedFile(Long domainSeq, TemporaryFile src) {
		Date now = new Date();
		this.inserted = now;	
		this.useClass = 1;
		
		this.id = src.getId();
		this.setKey = src.getSetKey();
		this.name = src.getName();
		this.fileExt = src.getExt();
		this.fileFullPath = src.getFullPath();
		this.mimeType = src.getMimeType();
		this.fileDate = src.getFileDate();
		this.paramName = src.getParamName();
		this.fileSize = src.getSize();
		this.domain = new HierarchyItem(domainSeq);
		
	}
	
	public IntegratedFile(TemporaryFile src) {
		Date now = new Date();
		this.inserted = now;	
		this.useClass = 1;
		
		this.id = src.getId();
		this.setKey = src.getSetKey();
		this.name = src.getName();
		this.fileExt = src.getExt();
		this.fileFullPath = src.getFullPath();
		this.mimeType = src.getMimeType();
		this.fileDate = src.getFileDate();
		this.paramName = src.getParamName();
		this.fileSize = src.getSize();
		
	}
	
	public IntegratedFile(String id, String fileName, String fileExt, String fileFullPath, String mimeType, String paramName, String fileDate, String setKey, Integer fileSize) {
		
		this.id = id;		
		this.name = fileName;
		this.fileExt = fileExt;
		this.fileFullPath = fileFullPath;
		this.mimeType = mimeType;
		this.paramName = paramName;
		this.fileDate = fileDate;
		this.setKey = setKey;
		this.fileSize = fileSize;
		this.inserted = new Date();
	}
	public IntegratedFile(String id, String fileName, String fileExt,String fileFullPath, String mimeType, String paramName, String fileDate, String setKey, Integer fileSize, String note, Integer useClass) {
		this.id = id;		
		this.name = fileName;
		this.fileExt = fileExt;
		this.fileFullPath = fileFullPath;
		this.mimeType = mimeType;
		this.paramName = paramName;
		this.fileDate = fileDate;
		this.setKey = setKey;
		this.fileSize = fileSize;
		this.inserted = new Date();		
		this.note = note;
		this.useClass = useClass;
	}

	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	public String getFileExt() {
		return fileExt;
	}
	public void setFileExt(String fileExt) {
		this.fileExt = fileExt;
	}
	public String getFileFullPath() {
		return fileFullPath;
	}
	public void setFileFullPath(String fileFullPath) {
		this.fileFullPath = fileFullPath;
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

	public String getMimeType() {
		return mimeType;
	}
	public void setMimeType(String mimeType) {
		this.mimeType = mimeType;
	}
	public String getFileDate() {
		return fileDate;
	}
	public void setFileDate(String fileDate) {
		this.fileDate = fileDate;
	}
	public String getSetKey() {
		return setKey;
	}
	public void setSetKey(String setKey) {
		this.setKey = setKey;
	}
	public String getParamName() {
		return paramName;
	}
	public void setParamName(String paramName) {
		this.paramName = paramName;
	}
	public Integer getFileSize() {
		return fileSize;
	}
	public void setFileSize(Integer fileSize) {
		this.fileSize = fileSize;
	}
	
	public long getDownloaded() {
		return downloaded;
	}

	public void setDownloaded(long downloaded) {
		this.downloaded = downloaded;
	}

	public HierarchyItem getDomain() {
		return domain;
	}
	public void setDomain(HierarchyItem domain) {
		this.domain = domain;
	}

	public Firmware getFirmware() {
		return firmware;
	}

	public void setFirmware(Firmware firmware) {
		this.firmware = firmware;
	}	
	
	public TemporaryFile ToTempFile() {
		return new TemporaryFile(this);
	}
}
