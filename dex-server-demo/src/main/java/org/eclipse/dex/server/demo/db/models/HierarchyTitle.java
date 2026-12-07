package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;


@Entity
@Table(name="hierarchy_title", uniqueConstraints = { @UniqueConstraint( columnNames = { "hierarchy_group_seq", "depth" })})
public class HierarchyTitle{
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "depth";
	
	@Transient
	public static String DEFAULT_FILTER = "seq,depth,name,inserted,updated,icon";
	
	@Id
//    @SequenceGenerator(name = "hierarchy_title_seq", sequenceName = "hierarchy_title_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "hierarchy_title_seq") 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;		
		

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "hierarchy_group_seq", referencedColumnName="seq")
	private HierarchyGroup group;
	
	
	private Long depth;
	
    @Column(length=100, nullable=false)
	private String name;
    
    @Column(length=32)
	private String icon;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date updated;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
    private Date inserted;	
	
	
	public HierarchyTitle() {
		 
		
	}
	
	public HierarchyTitle(HierarchyGroup group) {
		this.group = group;	
	}
	
	public HierarchyTitle(Long seq) {
		this.seq = seq;	
	}
	
	public HierarchyTitle(HierarchyGroup group, Long depth) {	
		this.group = group;
		this.depth = depth;
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public HierarchyGroup getGroup() {
		return group;
	}

	public void setGroup(HierarchyGroup group) {
		this.group = group;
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

	public String getIcon() {
		return icon;
	}

	public void setIcon(String icon) {
		this.icon = icon;
	}	
	
}
