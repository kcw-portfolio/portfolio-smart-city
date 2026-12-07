package org.eclipse.dex.server.demo.db.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

//level
@Entity
@Table(name="user_level")
public class UserLevel {

	//기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "id:asc";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,id,name,name_en,permissions,inserted,updated";	
	
	@Id
//    @SequenceGenerator(name = "user_level_seq", sequenceName = "user_level_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "user_level_seq") 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;	
	
	@Column(name= "user_auth_level_id", unique = true)	
	private Long id;
    
	@Column(length=200)
	private String name;
	
	@Column(length=200)
	private String name_en;
	
	@JsonProperty("permissions")
	@Column(length=255)
	private String rights;
    
    private String note;
	
    @Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;

//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;
		
	
	@OneToMany(fetch = FetchType.LAZY , mappedBy = "level", cascade = CascadeType.ALL )
    @JsonIgnore
    private List<User> users = new ArrayList<User>();
		
	
	public UserLevel() {
	
	}
	
	public UserLevel(Long id, String name, String name_en, String rights) {
		super();
		this.id = id;
		this.name = name;
		this.name_en = name_en;
		this.rights = rights;
		this.inserted =new Date();
	}
	
	public UserLevel(Long id, String name, String name_en,String rights,String note, Integer useClass) {
		super();
		this.id = id;
		this.name = name;
		this.name_en = name_en;
		this.rights = rights;
		this.useClass = useClass;
		this.inserted =new Date();
	}	
	
	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getName_en() {
		return name_en;
	}

	public void setName_en(String name_en) {
		this.name_en = name_en;
	}

	public List<User> getUsers() {
		return users;
	}

	public void setUsers(List<User> users) {
		this.users = users;
	}

	public String getRights() {
		return rights;
	}	

	public void setRight(String rights) {
		this.rights = rights;
	}
	
	@JsonProperty("permissions")
	public String[] getPermissions() {
		return (rights == null || rights.length() == 0 ? null : this.rights.split(","));
	}
	
	@JsonProperty("permissions")
	public void setPermissions(String[] rights) {
		if(rights == null) {
			this.rights = null;
		}else if(rights.length == 0) {
			this.rights = "";
		}else {
			this.rights = String.join(",",rights);
		}		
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

	public void setRights(String rights) {
		this.rights = rights;
	}
	
	
}
