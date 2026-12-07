package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name="user_permission_value")
public class UserPermissionValue {

	//기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "inserted:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,value,user[seq,id,name],rights[seq,id,name,write],inserted,updated";	
	
	@Id
//    @SequenceGenerator(name = "user_auth_right_value_seq", sequenceName = "user_auth_right_value_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "user_auth_right_value_seq")    
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;
    
    private String value;   
	    
    private String note;
	
    @Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;

//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;
	
    @ManyToOne
	@JoinColumns({
		@JoinColumn(name = "user_seq", nullable = false)
	})		
	private User user;
	
    @ManyToOne
	@JoinColumns({
		@JoinColumn(name = "right_seq", nullable = false)
	})		
	private UserPermission rights;
    
	
	public UserPermissionValue() {
		this.useClass = 1;
		this.inserted = new Date();
	}
	
	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}
	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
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

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public UserPermission getRights() {
		return rights;
	}

	public void setRights(UserPermission rights) {
		this.rights = rights;
	}
	
}
