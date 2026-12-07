package org.eclipse.dex.server.demo.db.models;

import java.io.Serializable;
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
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;
import org.hibernate.annotations.Where;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;


@Entity
@Table(name="hierarchy_group")
public class HierarchyGroup implements Serializable{
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,id,name,maxDepth,updated,inserted,slug";
	
	@Id
//    @SequenceGenerator(name = "hierarchy_group_seq", sequenceName = "hierarchy_group_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "hierarchy_group_seq") 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;	
	
    @Column(length=100, nullable=false, unique=true)
	private String id;
    
    @JsonInclude(Include.NON_NULL)
    @Column(length=100)
    private String name;
    
    @Column(nullable = false, columnDefinition = "int default 0")
    private Long maxDepth;
    
    @JsonInclude(Include.NON_NULL)
    @Column(length=128)
    private String slug;   
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date updated;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date inserted;	

	@Where(clause = "depth = 0")
	@OrderBy(value = "rootOrder,childOrder")
	@OneToMany(mappedBy="hierarchyGroup", fetch = FetchType.LAZY, orphanRemoval = true)
	@JsonProperty("children")
	@JsonIgnoreProperties({"hierarchyGroup","children","rootOrder","childOrder","users","devices","files", "storeSimulations", "storePCs"})
    private List<HierarchyItem> items = new ArrayList<HierarchyItem>();	
	
	@OneToMany(mappedBy="hierarchyGroup", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
	@JsonIgnore	
    private List<HierarchyItem> allItems = new ArrayList<HierarchyItem>();	
	
	@JsonIdentityInfo(generator=ObjectIdGenerators.PropertyGenerator.class, property="seq")
	@JsonIdentityReference(alwaysAsId=true)
	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "unclassified_seq", referencedColumnName="seq")	
    private HierarchyItem unclassified;	
	
	public HierarchyGroup() {
		
		
	}	
	
	public HierarchyGroup(Long seq) {
		this.seq = seq;		
	}	
	
	public List<HierarchyItem> getItems() {
		return items;
	}

	public void setItems(List<HierarchyItem> items) {
		this.items = items;
	}	
	
	public List<HierarchyItem> getAllItems() {
		return allItems;
	}

	public void setAllItems(List<HierarchyItem> allItems) {
		this.allItems = allItems;
	}

	public HierarchyGroup(String id) {		
		this.id = id;
	}
	
	public HierarchyGroup(Long seq, String id, Date updated, Date inserted) {
		super();
		this.seq = seq;
		this.id = id;
		this.updated = updated;
		this.inserted = inserted;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}	

	public HierarchyItem getUnclassified() {
		return unclassified;
	}

	public void setUnclassified(HierarchyItem unclassified) {
		this.unclassified = unclassified;
	}

	public Long getMaxDepth() {
		return maxDepth;
	}

	public void setMaxDepth(Long maxDepth) {
		this.maxDepth = maxDepth;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}	
	
}
