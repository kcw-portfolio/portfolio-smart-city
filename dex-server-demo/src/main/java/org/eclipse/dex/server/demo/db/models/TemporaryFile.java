package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name="file_temporary")
public class TemporaryFile {

	//기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "inserted:desc";
	
	@Transient
	public static String DEFAULT_FILTER = "key,paramName,name,ext,fileFullPath,mimeType,size,fileDate";		

    @Id
    private String setKey;		//uuid    
    
	private String id;		//fileDate+_+key(uuid)		
	
    @Column(name = "param_name")
    private String paramName;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "ext")
    private String ext;
    
    @Column(name = "full_path")
    private String fullPath;
    
    @Column(name = "mime_type")
    private String mimeType;   
        
    @Column(name = "file_date")
    private String fileDate;
    
    @Column(name = "size")
    private Integer size;   
       
	private String note;
	
	@Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;

//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;
	
	public TemporaryFile() {
		Date now = new Date();
		this.inserted = now;	
		this.useClass = 1;
	}
	
	public TemporaryFile(String setKey) {
		this.setKey = setKey;
	}
	
	public TemporaryFile(IntegratedFile file) {
		
		this.inserted = file.getInserted();			
		this.id = file.getId();
		this.setKey = file.getSetKey();
		this.name = file.getName();
		this.ext = file.getFileExt();
		this.fullPath = file.getFileFullPath();
		this.mimeType = file.getMimeType();
		this.fileDate = file.getFileDate();
		this.paramName = file.getParamName();
		this.size = file.getFileSize();
	}
	
	public TemporaryFile(String id, String name, String paramName, String ext, String fullPath, String mimeType, String fileDate, Integer size) {
		this.id = id;
		this.name = name;		
		this.paramName = paramName;
		this.ext = ext;
		this.fullPath = fullPath;
		this.mimeType = mimeType;
		this.fileDate = fileDate;
		this.size = size;		
		this.inserted = new Date();
	}
	public TemporaryFile(String id, String name, String paramName, String ext,String fullPath, String mimeType, String fileDate, Integer size, String note, Integer useClass) {
		this.id = id;
		this.name = name;
		this.paramName = paramName;		
		this.ext = ext;
		this.fullPath = fullPath;
		this.mimeType = mimeType;
		this.fileDate = fileDate;
		this.size = size;		
		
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
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getExt() {
		return ext;
	}
	public void setExt(String ext) {
		this.ext = ext;
	}
	public String getFullPath() {
		return fullPath;
	}
	public void setFullPath(String fullPath) {
		this.fullPath = fullPath;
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
	public Integer getSize() {
		return size;
	}
	public void setSize(Integer size) {
		this.size = size;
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
	
	
}
