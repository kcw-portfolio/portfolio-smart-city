package org.eclipse.dex.server.demo.db.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "user_account")
public class User {

	// 기본 정렬 칼럼 지정
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,id,name,name_en,phone,email,alias,inserted,updated,level[seq,id,name,name_en,rights,permissions],permissions,userRightValues[seq,value],domain[seq,name,parent,arrange,childrenCount,id]";

	@Id
//	@SequenceGenerator(name = "user_seq", sequenceName = "user_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "user_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column(length = 50, unique = true)
	private String id;

	@Column(length = 100)
	private String name;

	@Column(length = 200)
	private String name_en;

	// 수정시 반영 안되므로 주석 처리
	private String password;

	@Column(length = 50)
	private String phone;

	@Column(length = 100, unique = true, nullable = false)
	private String email;

	private String alias;

	private String note;
	
	@JsonIgnore
	@JsonProperty("permissions")
	private String permission;
	
//	@Transient
//	private List<UserPermission> permissions;

//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date updated;

	@Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;

	@ManyToOne
	@JoinColumns({ @JoinColumn(name = "user_level_seq", nullable = true) })
	private UserLevel level;

//	@ManyToOne
//	@JoinColumns({ @JoinColumn(name = "user_permission_seq", nullable = true) })
//	private UserPermission permission;

	@JsonIgnoreProperties({ "hierarchyGroup", "depth", "children", "rootOrder", "childOrder", "users", "devices",
			"files", "storeSimulations", "storePCs", "items", "updated", "inserted" })
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumns({ @JoinColumn(name = "hierarchy_item_seq", nullable = true, referencedColumnName = "seq") })
	private HierarchyItem domain;

	@OneToMany(fetch = FetchType.EAGER, mappedBy = "user", cascade = CascadeType.ALL)
	@JsonIgnore
	private List<UserPermissionValue> authRightValues = new ArrayList<UserPermissionValue>();

	@Transient
	@JsonIgnore
	private Set<String> allowedEvent = new HashSet<String>();

	public User() {
		this.useClass = 1;
	}

	public User(String id, String name, String name_en, String password, String phone, String email, String alias) {
		super();
		this.id = id;
		this.name = name;
		this.name_en = name_en;
		this.password = password;
		this.phone = phone;
		this.email = email;
		this.alias = alias;
		this.inserted = new Date();
	}

	public User(String id, String name, String name_en, String password, String phone, String email, String alias,
			String note, Integer useClass) {
		super();
		this.id = id;
		this.name = name;
		this.name_en = name_en;
		this.password = password;
		this.phone = phone;
		this.email = email;
		this.alias = alias;
		this.note = note;
		this.useClass = useClass;
		this.inserted = new Date();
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

	@JsonIgnore
	public String getPassword() {
		return password;
	}

	@JsonProperty
	public void setPassword(String password) {
		this.password = password;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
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

	public UserLevel getLevel() {
		return level;
	}

	public void setLevel(UserLevel level) {
		this.level = level;
	}

	public String getPermission() {
		return permission;
	}

	public void setPermission(String permission) {
		this.permission = permission;
	}

	public List<UserPermissionValue> getUserRightValues() {
		return authRightValues;
	}

//
//	public List<UserPermission> getPermissions() {
//		UserPermissionRepository pRepository = RepositoryInterceptor.generateRepository(UserPermissionRepository.class);
//		List<UserPermission> result = new ArrayList<>();
//		if(this.permission != null) {
//			String[] permit = this.permission.split(",");
//			for(String str : permit) {
//				UserPermission up = pRepository.findOneById(str);
//				if(up != null) 
//					result.add(up);
//			}
//		}
//		return result;
//	}
//
//	public void setPermissions(List<UserPermission> permissions) {
//		if(permissions == null) 
//			return;
//		
//		UserPermissionRepository pRepository = RepositoryInterceptor.generateRepository(UserPermissionRepository.class);
//		List<String> pre = new ArrayList<>();
//		for(UserPermission up : permissions) {
//			String id = pRepository.findOneBySeq(up.getSeq()).getId();
//			if(id != null) 
//				pre.add(id);
//		}
//		String result = StringUtils.join(pre,",");
//		this.permission = result;
//	}
	
	@JsonProperty("permissions")
	public String[] getPermissions() {
		return (permission == null || permission.length() == 0 ? null : this.permission.split(","));
	}
	
	@JsonProperty("permissions")
	public void setPermissions(String[] rights) {
		if(rights == null) {
			this.permission = null;
		}else if(rights.length == 0) {
			this.permission = "";
		}else {
			this.permission = String.join(",",rights);
		}		
	}

//

	public void setUserRightValues(List<UserPermissionValue> authRightValues) {
		this.authRightValues = authRightValues;
	}

	public List<UserPermissionValue> getAuthRightValues() {
		return authRightValues;
	}

	public void setAuthRightValues(List<UserPermissionValue> authRightValues) {
		this.authRightValues = authRightValues;
	}

	public HierarchyItem getDomain() {
		return domain;
	}

	public void setDomain(HierarchyItem domain) {
		this.domain = domain;
	}

	public Set<String> getAllowedEvent() {
		return allowedEvent;
	}

	@Override
	public String toString() {
		return "User [seq=" + seq + ", id=" + id + ", name=" + name + ", name_en=" + name_en + ", password=" + password + ", phone=" + phone + ", email=" + email + ", alias=" + alias + ", note=" + note + ", permission=" + permission + ", inserted=" + inserted + ", updated=" + updated + ", useClass=" + useClass + ", level=" + level /*+ ", domain=" + domain + ", authRightValues=" + authRightValues + ", allowedEvent=" + allowedEvent*/ + "]";
	}
	
	public static class UserDto {
		private Long seq;
		private String id;
		private String name;
		private String name_en;
		private String password;
		private String phone;
		private String email;
		private String alias;
		private String note;
		private List<UserPermission> permissions;
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date inserted;
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date updated;
		private Integer useClass;
		private UserLevel level;
		private HierarchyItem domain;
		private List<UserPermissionValue> authRightValues = new ArrayList<UserPermissionValue>();
		private Set<String> allowedEvent = new HashSet<String>();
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
		public String getPassword() {
			return password;
		}
		public void setPassword(String password) {
			this.password = password;
		}
		public String getPhone() {
			return phone;
		}
		public void setPhone(String phone) {
			this.phone = phone;
		}
		public String getEmail() {
			return email;
		}
		public void setEmail(String email) {
			this.email = email;
		}
		public String getAlias() {
			return alias;
		}
		public void setAlias(String alias) {
			this.alias = alias;
		}
		public String getNote() {
			return note;
		}
		public void setNote(String note) {
			this.note = note;
		}
		public List<UserPermission> getPermissions() {
			return permissions;
		}
		public void setPermissions(List<UserPermission> permissions) {
			this.permissions = permissions;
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
		public UserLevel getLevel() {
			return level;
		}
		public void setLevel(UserLevel level) {
			this.level = level;
		}
		public HierarchyItem getDomain() {
			return domain;
		}
		public void setDomain(HierarchyItem domain) {
			this.domain = domain;
		}
		public List<UserPermissionValue> getAuthRightValues() {
			return authRightValues;
		}
		public void setAuthRightValues(List<UserPermissionValue> authRightValues) {
			this.authRightValues = authRightValues;
		}
		public Set<String> getAllowedEvent() {
			return allowedEvent;
		}
		public void setAllowedEvent(Set<String> allowedEvent) {
			this.allowedEvent = allowedEvent;
		}
		@Override
		public String toString() {
			return "UserDto [seq=" + seq + ", id=" + id + ", name=" + name + ", name_en=" + name_en + ", password=" + password + ", phone=" + phone + ", email=" + email + ", alias=" + alias + ", note=" + note + ", permissions=" + permissions + ", inserted=" + inserted + ", updated=" + updated + ", useClass=" + useClass + ", level=" + level + ", domain=" + domain + ", authRightValues=" + authRightValues + ", allowedEvent=" + allowedEvent + "]";
		}
		
	}

}
