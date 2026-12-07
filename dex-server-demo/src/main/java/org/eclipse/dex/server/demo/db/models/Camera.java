package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "camera")
public class Camera {

	private static final Logger LOG = LoggerFactory.getLogger(Camera.class);

	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,name,domain,sourceUrl,streamUrl,ip,port,id,password,latitude,longitude,deviceId,deviceType,channel,nvrIp,note,inserted,updated,useClass";

	@Id
//	@SequenceGenerator(name = "camera_seq", sequenceName = "camera_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "camera_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column(name = "name")
	private String name;

	@Column(name = "domain")
	private String domain;

	// Add Column For NVR
	@Column(name = "channel")
	private Integer channel;

	// Add Column For NVR
	@Column(name = "nvrIp")
	private String nvrIp;
	
	@Column(name = "sourceUrl")
	private String sourceUrl;

	@Column(name = "streamUrl")
	private String streamUrl;
	
	// Delete Column For NVR
	// @Column(name = "ip")
	// private String ip;

	// Delete Column For NVR
	// @Column(name = "port")
	// private String port;

	@Column(name = "id")
	private String id;

	@Column(name = "password")
	private String password;

	@Column(name = "latitude")
	private Double latitude;

	@Column(name = "longitude")
	private Double longitude;
	
	@Column(name = "device_id", unique = true)
	private String deviceId;
	
	@Column(name = "device_type")
	private String deviceType;

//	@Column(name="loc")
//	private String loc;

	@Column
	private String note;

	@Column(columnDefinition = "int default 1", insertable = false)
	private Integer useClass;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date updated;

	public Camera() {}
	
	// Add Contructor For NVR
	public Camera(Long seq, String name, String domain, int channel, String nvrIp, String sourceUrl,
			String streamUrl, String id, String password, Double latitude, Double longitude, String note,
			Integer useClass, Date inserted, Date updated, String deviceId, String deviceType) {
		super();
		this.seq = seq;
		this.name = name;
		this.domain = domain;
		this.channel = channel;
		this.nvrIp = nvrIp;
		this.sourceUrl = sourceUrl;
		this.streamUrl = streamUrl;
		this.id = id;
		this.password = password;
		this.latitude = latitude;
		this.longitude = longitude;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.updated = updated;
		this.deviceId = deviceId;
		this.deviceType = deviceType;
	}

	/** Delete Contructor For NVR
	public Camera(Long seq, String name, String domain, int channel, String profile, String sourceUrl, String streamUrl,
			String ip, String port, String id, String password, Double latitude, Double longitude, String note,
			Integer useClass, Date inserted, Date updated) {
		super();
		this.seq = seq;
		this.name = name;
		this.domain = domain;
		this.channel = channel;
		this.profile = profile;
		this.sourceUrl = sourceUrl;
		this.streamUrl = streamUrl;
		this.ip = ip;
		this.port = port;
		this.id = id;
		this.password = password;
		this.latitude = latitude;
		this.longitude = longitude;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.updated = updated;
	}
	*/

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDomain() {
		return domain;
	}

	public void setDomain(String domain) {
		this.domain = domain;
	}
	
	// Add For NVR
	public String getNvrIp() {
		return nvrIp;
	}
	
	// Add For NVR
	public void setNvrIp(String nvrIp) {
		this.nvrIp = nvrIp;
	}

	public Integer getChannel() {
		return channel;
	}

	public void setChannel(Integer channel) {
		this.channel = channel;
	}
	
	public String getSourceUrl() {
		return sourceUrl;
	}

	public void setSourceUrl(String sourceUrl) {
		this.sourceUrl = sourceUrl;
	}

	public String getStreamUrl() {
		return streamUrl;
	}

	public void setStreamUrl(String streamUrl) {
		this.streamUrl = streamUrl;
	}
	
	/** Delete For NVR
	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getPort() {
		return port;
	}

	public void setPort(String port) {
		this.port = port;
	}
	*/
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Integer getUseClass() {
		return useClass;
	}

	public void setUseClass(Integer useClass) {
		this.useClass = useClass;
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

	public static Logger getLog() {
		return LOG;
	}
	
	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getDeviceType() {
		return deviceType;
	}

	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}

}