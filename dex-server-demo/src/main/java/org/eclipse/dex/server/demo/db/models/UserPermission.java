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

@Entity
@Table(name="user_permission")
public class UserPermission {
	
	//기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "id";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,id,name,name_en,script,script_en,useValue,inserted,updated";	
	
	@Id
    // @SequenceGenerator(name = "user_auth_right_seq", sequenceName = "user_auth_right_seq", allocationSize = 1)
    // @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "user_auth_right_seq")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

	@Column(length=200)
	private String id;
	
	@Column(length=200, nullable = true)
	private String name;
	
	@Column(length=200)
	private String name_en;	
	
	private String script;
	
	private String script_en;
	
	private boolean useValue ;
	
	@Column(length=255)
	private String chain;
	
	private String note;
	
	@Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;

	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;	
	
	@OneToMany(fetch = FetchType.LAZY , mappedBy = "rights", cascade = CascadeType.ALL )
    @JsonIgnore
    private List<UserPermissionValue> authRightValues= new ArrayList<UserPermissionValue>();
	
//	@OneToMany(fetch = FetchType.LAZY , mappedBy = "permission", cascade = CascadeType.ALL )
//    @JsonIgnore
//    private List<User> users= new ArrayList<User>();
	
	public UserPermission() {
		this.useClass = 1;
	}
	
	public UserPermission(Long seq, String id, String name, String name_en, String script, String script_en, boolean useValue, String chain) {
		super();
		
		this.id = id;
		this.name = name;
		this.name_en = name_en;
		this.script = script;
		this.script_en = script_en;
		this.useValue = useValue;
		this.chain = chain;
	
	}
	
	public UserPermission(Long seq, String id, String name, String name_en, String script, String script_en, String note, boolean useValue,String chain,  Integer useClass, Date inserted, Date updated) {
		super();
		
		this.id = id;
		this.name = name;
		this.name_en = name_en;
		this.script = script;
		this.script_en = script_en;
		this.useValue = useValue;
		this.chain = chain;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.updated = updated;
		
	}


	public Long getSeq() {
		return seq;
	}


	public void setSeq(Long seq) {
		this.seq = seq;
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

	public String getName_en() {
		return name_en;
	}

	public void setName_en(String name_en) {
		this.name_en = name_en;
	}	
	
	public String getScript() {
		return script;
	}

	public void setScript(String script) {
		this.script = script;
	}

	public String getScript_en() {
		return script_en;
	}

	public void setScript_en(String script_en) {
		this.script_en = script_en;
	}
	
	public boolean isUseValue() {
		return useValue;
	}

	public void setUseValue(boolean useValue) {
		this.useValue = useValue;
	}

	public String getChain() {
		return chain;
	}

	public void setChain(String chain) {
		this.chain = chain;
	}

	public List<UserPermissionValue> getAuthRightValues() {
		return authRightValues;
	}

	public void setAuthRightValues(List<UserPermissionValue> authRightValues) {
		this.authRightValues = authRightValues;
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

	public List<UserPermissionValue> getUserRightValues() {
		return authRightValues;
	}

	public void setUserRightValues(List<UserPermissionValue> authRightValues) {
		this.authRightValues = authRightValues;
	}

	@Override
	public String toString() {
		return "AuthRight [seq=" + seq + ", id=" + id + ", name=" + name + ", name_en=" + name_en + ", script=" + script
				+ ", script_en=" + script_en + ", useValue=" + useValue + ", chain=" + chain + ", note=" + note
				+ ", useClass=" + useClass + ", inserted=" + inserted + ", updated=" + updated + "]";
	}

}
