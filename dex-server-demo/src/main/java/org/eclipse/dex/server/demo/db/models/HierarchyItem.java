package org.eclipse.dex.server.demo.db.models;

import java.util.ArrayList;
import java.util.Date;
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
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;
import org.hibernate.annotations.Formula;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;


@Entity
@Table(name="hierarchy_item", uniqueConstraints = { @UniqueConstraint( columnNames = { "hierarchy_group_seq", "id" })})
public class HierarchyItem{
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "rootOrder,childOrder";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,parent,depth,name,arrange,useClass,updated,inserted,childrenCount,id,files,address,tel,icon";
	
	@Id
//    @SequenceGenerator(name = "hierarchy_item_seq", sequenceName = "hierarchy_item_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "hierarchy_item_seq") 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;	

//	@JsonBackReference("category")
	@JsonIdentityInfo(generator=ObjectIdGenerators.PropertyGenerator.class, property="id")
	@JsonIdentityReference(alwaysAsId=true)	
	@JsonIgnore
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "hierarchy_group_seq", referencedColumnName="seq")
    private HierarchyGroup hierarchyGroup;

	@JsonIdentityInfo(generator=ObjectIdGenerators.PropertyGenerator.class, property="seq")
	@JsonIdentityReference(alwaysAsId=true)
	@JsonProperty("parent")
	@JsonInclude(Include.NON_NULL)
	@ManyToOne(fetch = FetchType.EAGER, optional = true)
	@JoinColumn(name = "parent_seq", referencedColumnName="seq")
	private HierarchyItem parent;		

	@JsonInclude(Include.NON_NULL)
	@JsonIgnoreProperties({"hierarchyGroup","rootOrder","childOrder","users","devices", "typeDevices", "files", "storePCs", "storeSimulations"})	
	@OneToMany(mappedBy="parent", fetch = FetchType.LAZY, orphanRemoval = true)
	@OrderBy(value = "rootOrder,childOrder")
	private List<HierarchyItem> children = new ArrayList<HierarchyItem>();		
	
	@JsonIgnore
	@OneToMany(mappedBy="domain", fetch = FetchType.LAZY)
	private List<User> users;		

	@JsonIgnore
	@JsonManagedReference("device")
	@OneToMany(mappedBy="domain", fetch = FetchType.LAZY)
	private List<Device> devices;	
	
	@JsonIgnore
	@JsonManagedReference("type")
	@OneToMany(mappedBy="type", fetch = FetchType.LAZY)
	private List<Device> typeDevice;	
	
	@JsonIgnore
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@JsonManagedReference("files")
	@OneToMany(mappedBy="domain", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	private Set<IntegratedFile> files;	
	
//	@JsonIgnore	
//	@OneToMany(mappedBy="domain", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
//	private List<StoreSimulation> storeSimulations;	
//	
//	@JsonIgnore
//	@JsonProperty(access = JsonProperty.Access.READ_ONLY)	
//	@OneToMany(mappedBy="domain", fetch = FetchType.LAZY)
//	private List<StorePc> storePCs;	

	@JsonProperty("depth")
	private Long depth;
	
	@Column(nullable = false)
	private String name;	
	
	@Column(name = "root_order")
	private Long rootOrder;
	
	@Column(name = "child_order")
	private Long childOrder;
	
    @JsonInclude(Include.NON_NULL)
    @Column(length=30)
    private String tel;
    
    @JsonInclude(Include.NON_NULL)
    @Column(length=100)
    private String address;
    
    @JsonInclude(Include.NON_NULL)
    @Column(length=32)
	private String icon;
    
    @JsonInclude(Include.NON_NULL)
    @Column(length=30, nullable=true)
    private String id;
    
    @Column(name = "use_class", columnDefinition = "int default 1")
    private Integer useClass;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date updated;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date inserted;	
	
	@Formula("(select count(*) from hierarchy_item p where p.parent_seq = seq)")
	@Column(name = "children_count")
	private int childrenCount;	
	
	@Transient
	private String position;	
	
	@JsonIgnore
	@Transient
	private boolean matched;	
	
	@JsonInclude(Include.NON_NULL)
	@Transient
	private List<String> temporaryFileKeys;
	
	@JsonIgnoreProperties({"item"})	
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@JsonInclude(Include.NON_EMPTY)	
	@Transient
	private List items;		
 
	public HierarchyItem() {
		
	}
	
	public HierarchyItem(Long seq) {
		this.seq = seq;
	}
	
	public HierarchyItem(HierarchyGroup group, String name) {
		this.hierarchyGroup = group;
		this.name = name;
	}
	
	public HierarchyItem(HierarchyGroup group, String name, long depth, long rootOrder, long childOrder, Date inserted, Date updated) {
		this(group, name);
		this.rootOrder = rootOrder;
		this.childOrder = childOrder;
		this.depth = depth;
		this.inserted = inserted;
		this.updated = updated;
	}
	
	public Integer getUseClass() {
		return useClass;
	}

	public void setUseClass(Integer useClass) {
		this.useClass = useClass;
	}

	public HierarchyItem(HierarchyGroup group) {
		this.hierarchyGroup = group;		
	}
	
	public HierarchyItem(HierarchyGroup group, Long seq) {
		this.hierarchyGroup = group;
		this.seq = seq;
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}	

	public HierarchyGroup getHierarchyGroup() {
		return hierarchyGroup;
	}

	public void setHierarchyGroup(HierarchyGroup hierarchyGroup) {
		this.hierarchyGroup = hierarchyGroup;
	}

	public HierarchyItem getParent() {
		return parent;
	}

	public void setParent(HierarchyItem parent) {
		this.parent = parent;
	}

	public List<HierarchyItem> getChildren() {
		return children;
	}

	public void setChildren(List<HierarchyItem> children) {
		this.children = children;
	}

	public Long getDepth() {
		return depth;
	}

	public void setDepth(Long depth) {
		this.depth = depth;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}			

	public Long getRootOrder() {
		return rootOrder;
	}

	public void setRootOrder(Long rootOrder) {
		this.rootOrder = rootOrder;
	}

	public Long getChildOrder() {
		return childOrder;
	}

	public void setChildOrder(Long childOrder) {
		this.childOrder = childOrder;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@JsonIgnore
	public String getPosition() {
		return position;
	}

	@JsonProperty
	public void setPosition(String position) {
		this.position = position;
	}	
	
	public List<User> getUsers() {
		return users;
	}

	public void setUsers(List<User> users) {
		this.users = users;
	}

	public List<Device> getDevices() {
		return devices;
	}

	public void setDevices(List<Device> devices) {
		this.devices = devices;
	}

	public List<Device> getTypeDevice() {
		return typeDevice;
	}

	public void setTypeDevice(List<Device> typeDevice) {
		this.typeDevice = typeDevice;
	}

	public boolean isMatched() {
		return matched;
	}

	public void setMatched(boolean matched) {
		this.matched = matched;
	}
	
	@JsonProperty("arrange")
	@JsonInclude(Include.NON_EMPTY)
	public Double getArrange() {		
		return ((rootOrder == null || childOrder == null) ? null : rootOrder > 0 ? Double.parseDouble(rootOrder + "." + childOrder) : rootOrder);
	}

	public List getItems() {
		return items;
	}

	public void setItems(List items) {
		this.items = items;
	}	
	
	public Set<IntegratedFile> getFiles() {
		return files;
	}	
	
	public void setFiles(Set<IntegratedFile> files) {
		this.files = files;
	}	
	
//	public List<StoreSimulation> getStoreSimulations() {
//		return storeSimulations;
//	}
//
//	public void setStoreSimulations(List<StoreSimulation> storeSimulations) {
//		this.storeSimulations = storeSimulations;
//	}
//
//	public List<StorePc> getStorePCs() {
//		return storePCs;
//	}
//
//	public void setStorePCs(List<StorePc> storePCs) {
//		this.storePCs = storePCs;
//	}

	public String getTel() {
		return tel;
	}

	public void setTel(String tel) {
		this.tel = tel;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}	
	
	public String getIcon() {
		return icon;
	}

	public void setIcon(String icon) {
		this.icon = icon;
	}

	public int getChildrenCount() {
		return childrenCount;
	}

	public void setChildrenCount(int childrenCount) {
		this.childrenCount = childrenCount;
	}

	@JsonSetter("files")
	public void setTemporaryKeys(List<String> keys) {		
		this.temporaryFileKeys = keys;
	}
	
	@JsonAnySetter
	public void setTempFiles(String name, Object value) throws Exception {
		
		 if ("files".equals(name) && value instanceof List) {
	            temporaryFileKeys = (List<String>)value;
	     }else {
	    	 throw new Exception("not supported type.");
	     }		
	}
	
	@JsonIgnore
	public List<String> getTemporaryFileKeys() {		
		 return temporaryFileKeys;	
	}

	@Override
	public String toString() {
		return "HierarchyItem [seq=" + seq + ", useClass = " + useClass + "]";
	}
	
	
	
	
//	@PreRemove
//    private void changeItemsDomain() {
//        System.out.println("preRemove : item");
//    }
	
	
	
}
