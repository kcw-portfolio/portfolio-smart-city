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

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "log_apis")
public class LogApis {
	
	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,method,path,search,body,status,ip,userId,userName,userExtra,os,osVersion,browser,browserVersion,inserted";
	
	@Id
//	@SequenceGenerator(name = "log_apis_Seq", sequenceName = "log_apis_Seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "log_apis_Seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;
	
	@Column(name = "method")
	private String method;	
	
	@Column(length=255)
	private String path;
	
	@Column(length=100)
	private String search;
	
	@Column(columnDefinition = "MEDIUMTEXT")
	private String body;
	
	@Column(nullable = false)
	private Integer status;
	
	@Column
	private String ip;
	
	@Column(name = "user_id")
	private String userId;
	
	@Column(name = "user_name")
	private String userName;
	
	@Column(name = "user_extra")
	private String userExtra;
	
	@Column(name = "os")
	private String os;
	
	@Column(name = "os_version")
	private String osVersion;
	
	@Column
	private String browser;
	
	@Column(name = "browser_version")
	private String browserVersion;
	
//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;

	public LogApis() {
		this.inserted = inserted;
	}

	public LogApis(String method, String path, String search, String body, Integer status, String ip, String userId,
			String userName, String userExtra, String os, String osVersion, String browser, String browserVersion) {
		super();
		this.method = method;
		this.path = path;
		this.search = search;
		this.body = body;
		this.status = status;
		this.ip = ip;
		this.userId = userId;
		this.userName = userName;
		this.userExtra = userExtra;
		this.os = os;
		this.osVersion = osVersion;
		this.browser = browser;
		this.browserVersion = browserVersion;
		this.inserted = new Date();
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getSearch() {
		return search;
	}

	public void setSearch(String search) {
		this.search = search;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getUserExtra() {
		return userExtra;
	}

	public void setUserExtra(String userExtra) {
		this.userExtra = userExtra;
	}

	public String getOs() {
		return os;
	}

	public void setOs(String os) {
		this.os = os;
	}

	public String getOsVersion() {
		return osVersion;
	}

	public void setOsVersion(String osVersion) {
		this.osVersion = osVersion;
	}

	public String getBrowser() {
		return browser;
	}

	public void setBrowser(String browser) {
		this.browser = browser;
	}

	public String getBrowserVersion() {
		return browserVersion;
	}

	public void setBrowserVersion(String browserVersion) {
		this.browserVersion = browserVersion;
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	@Override
	public String toString() {
		return "LogApis [seq=" + seq + ", method=" + method + ", path=" + path + ", search=" + search + ", body=" + body
				+ ", status=" + status + ", ip=" + ip + ", userId=" + userId + ", userName=" + userName + ", userExtra="
				+ userExtra + ", os=" + os + ", osVersion=" + osVersion + ", browser=" + browser + ", browserVersion="
				+ browserVersion + ", inserted=" + inserted + "]";
	}
	
	
	
}
