package org.eclipse.dex.server.demo.db.models;

import java.security.PublicKey;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;
import org.eclipse.dex.server.security.SecurityInfo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;


@Entity
@Table(name="lwm2m_security")
public class HibSecurity {
	
	@Id
//	@SequenceGenerator(name = "HibSecurity_Seq", sequenceName = "HibSecurity_Seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "HibSecurity_Seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer securityId;
	
    // the client end-point
	@Column(length=200, unique = true)
    private String endpoint;

	@Transient
    private String modelNumber;		
    
	@Transient
    private String serialNumber;		
	
    // PSK
	@Column(unique = true, nullable = true)
    private String identity;
	
    private byte[] preSharedKey;

	//Support only PreSharedKeyInfo
    private PublicKey rawPublicKey;

    private boolean useX509Cert;
    
    @Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;
	
	private String note;
	
//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date updated;
	
	@Transient
	@JsonIgnore
	private SecurityInfo securityInfo;
	
    public HibSecurity() {
    		
		Date now = new Date();
		this.inserted = now;		
		this.useClass=1;
    }
    
    public HibSecurity(Integer securityId, String endpoint, String identity,
    		byte[] preSharedKey, PublicKey rawPublicKey, boolean useX509Cert, Integer resourceId,
			String value, String valueType, Date inserted, Integer type, Integer state) {
    	this.securityId = securityId;
		this.endpoint = endpoint;
		this.identity = identity;		
		this.preSharedKey = preSharedKey;		
		this.rawPublicKey = rawPublicKey;
		this.useX509Cert = useX509Cert;		
		this.useClass=1;
		Date now = new Date();
		this.updated = now;
	}	

    public HibSecurity(Integer securityId, String endpoint, String modelNumber, String serialNumber , String identity,
    		byte[] preSharedKey, PublicKey rawPublicKey, boolean useX509Cert, Integer resourceId,
			String value, String valueType, Date inserted, Integer type, Integer state) {
    	this.securityId = securityId;
		this.endpoint = endpoint;
		this.modelNumber = modelNumber;
		this.serialNumber = serialNumber;
		this.identity = identity;		
		this.preSharedKey = preSharedKey;		
		this.rawPublicKey = rawPublicKey;
		this.useX509Cert = useX509Cert;		
		this.useClass=1;
		Date now = new Date();
		this.updated = now;
	}	
    
	public Integer getSecurityId() {
		return securityId;
	}

	public void setSecurityId(Integer securityId) {
		this.securityId = securityId;
	}

	public String getEndpoint() {
		return endpoint;
	}

	public void setEndpoint(String endpoint) {
		this.endpoint = endpoint;
	}
	
	public String getModelNumber() {
		return modelNumber;
	}

	public void setModelNumber(String modelNumber) {
		this.modelNumber = modelNumber;
	}

	public String getSerialNumber() {
		return serialNumber;
	}

	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}

	public String getIdentity() {
		return identity;
	}

	public void setIdentity(String identity) {
		this.identity = identity;
	}

	public byte[] getPreSharedKey() {
		return preSharedKey;
	}

	public void setPreSharedKey(byte[] preSharedKey) {
		this.preSharedKey = preSharedKey;
	}

	public PublicKey getRawPublicKey() {
		return rawPublicKey;
	}

	public void setRawPublicKey(PublicKey rawPublicKey) {
		this.rawPublicKey = rawPublicKey;
	}

	public boolean useX509Cert() {
		return useX509Cert;
	}

	public void setUseX509Cert(boolean useX509Cert) {
		this.useX509Cert = useX509Cert;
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
	
	
	public boolean isUseX509Cert() {
		return useX509Cert;
	}
	
	public void setSecurityInfo(SecurityInfo securityInfo) {
		this.securityInfo = securityInfo;
	}
	
	public void update(SecurityInfo info) {
		//Support only PreSharedKeyInfo
		this.endpoint = info.getEndpoint();
		this.identity = info.getIdentity();
		this.preSharedKey = info.getPreSharedKey();
		this.rawPublicKey = info.getRawPublicKey();
		this.useX509Cert = info.useX509Cert();
		this.useX509Cert = info.useX509Cert();
	}	

	public void update(HibSecurity hibSecurity) {
		Date now = new Date();	
		//Support only PreSharedKeyInfo
		this.endpoint = hibSecurity.getEndpoint();
		this.identity = hibSecurity.getIdentity();
		this.preSharedKey = hibSecurity.getPreSharedKey();
		this.rawPublicKey = hibSecurity.getRawPublicKey();
		this.useX509Cert = hibSecurity.useX509Cert();		
		this.note = hibSecurity.getNote();
		this.updated = now;
	}

	public SecurityInfo getSecurityInfo() {
		//Security 객체로 반환		
		
		if(this.identity != null){
			return SecurityInfo.newPreSharedKeyInfo(this.endpoint, this.identity, this.preSharedKey);
		} else if(this.rawPublicKey != null){
			return SecurityInfo.newRawPublicKeyInfo(this.endpoint, this.rawPublicKey);
		} else if(this.useX509Cert == true){
			return SecurityInfo.newX509CertInfo(this.endpoint);
		} else{
			return null;
		}	
		//Support only PreSharedKeyInfo
		//return SecurityInfo.newPreSharedKeyInfo(this.endpoint, this.identity, this.preSharedKey);
	}	
}	
