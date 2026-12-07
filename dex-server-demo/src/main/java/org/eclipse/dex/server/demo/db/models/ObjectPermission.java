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
@Table(name="lwm2m_object_permission")
public class ObjectPermission {

	//기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "id:asc";
	
	@Transient
	public static String DEFAULT_FILTER = "id,create,delete,read,write,execute,observe,discover,resourceCount,inserted,updated,useClass";	
	
	
	@Id
	@Column(nullable=false)
	private Integer id;

	@Column(name="create_level")
	private Integer create;

	@Column(name="delete_level")
	private Integer delete;
	
	@Column(name="read_level")
	private Integer read;

	@Column(name="write_level")
	private Integer write;

	@Column(name="execute_level")
	private Integer execute;

	@Column(name="observe_level")
	private Integer observe;

	@Column(name="discover_level")
	private Integer discover;
		
	private String note;
	
	@Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;

//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;
	
	public ObjectPermission() {

	}
	
	public ObjectPermission(Integer id, Integer create, Integer delete,
			Integer read, Integer write, Integer execute, Integer observe, Integer discover) {
		super();
		this.id = id;
		this.create = create;
		this.delete = delete;
		this.read = read;
		this.write = write;
		this.execute = execute;
		this.observe = observe;
		this.discover = discover;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getCreate() {
		return create;
	}

	public void setCreate(Integer create) {
		this.create = create;
	}

	public Integer getDelete() {
		return delete;
	}

	public void setDelete(Integer delete) {
		this.delete = delete;
	}

	public Integer getRead() {
		return read;
	}

	public void setRead(Integer read) {
		this.read = read;
	}

	public Integer getWrite() {
		return write;
	}

	public void setWrite(Integer write) {
		this.write = write;
	}

	public Integer getExecute() {
		return execute;
	}

	public void setExecute(Integer execute) {
		this.execute = execute;
	}

	public Integer getObserve() {
		return observe;
	}

	public void setObserve(Integer observe) {
		this.observe = observe;
	}

	public Integer getDiscover() {
		return discover;
	}

	public void setDiscover(Integer discover) {
		this.discover = discover;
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

	public Integer getUseClass() {
		return useClass;
	}

	public void setUseClass(Integer useClass) {
		this.useClass = useClass;
	}




	
}