package org.eclipse.dex.server.demo.db.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "api_access_log")
public class ApiAccessLog {
	
	@Id
//	@SequenceGenerator(name = "api_access_log_Seq", sequenceName = "api_access_log_Seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "api_access_log_Seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;
	
	@Column(length=255)
	private String path;
	
	@Column(nullable = false)
	private Integer status;
	
	@Column(length=10)
	private String httpMethod;	
	
	@Column(length=20)
	private String userId;
	
	@Column(length=50)
	private String userEmail;
	
	@Column(length=100)
	private String hostAddress;
	
    private Integer hostPort;	
	
	@Column(columnDefinition="text")
	private String requestBody;
	
	@Column(length=100)
	private String pathParams;
	
	@Column(length=100)
	private String queryParams;
	
	@Column(length=100)
	private String description;
	
	@Column(length=100)
	private String note;		
	
//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
	private Date inserted;	
	
	public ApiAccessLog() {		
		this.inserted = new Date();		
	}	

	public ApiAccessLog(Integer status, String path, String userId, String userEmail, 
			String httpMethod, String hostAddress, Integer hostPort,
			String requestBody, String pathParams, String queryParams, String description,
			String note) {	
		this.status = status;
		this.path = path;
		this.userId = userId;
		this.userEmail = userEmail;
		this.httpMethod = httpMethod;
		this.hostAddress = hostAddress;
		this.hostPort = hostPort;	
		this.requestBody = requestBody;
		this.pathParams = pathParams;
		this.queryParams = queryParams;
		this.description = description;
		this.note = note;
		this.inserted = new Date();
	}
	
	public ApiAccessLog(Integer status, String path, User loginUser, String httpMethod, String hostAddress, Integer hostPort,
			String requestBody, String pathParams, String queryParams, String description,
			String note) {	
		this(status, path, null, null, httpMethod, hostAddress, hostPort, requestBody, pathParams, queryParams, description, note);
		
		if(loginUser != null) {
			this.userId = loginUser.getId();
			this.userEmail = loginUser.getEmail();
		}
	}

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}

	public String getHostAddress() {
		return hostAddress;
	}

	public void setHostAddress(String hostAddress) {
		this.hostAddress = hostAddress;
	}

	public Integer getHostPort() {
		return hostPort;
	}

	public void setHostPort(Integer hostPort) {
		this.hostPort = hostPort;
	}

	public String getHttpMethod() {
		return httpMethod;
	}

	public void setHttpMethod(String httpMethod) {
		this.httpMethod = httpMethod;
	}

	public String getRequestBody() {
		return requestBody;
	}

	public void setRequestBody(String requestBody) {
		this.requestBody = requestBody;
	}

	public String getPathParams() {
		return pathParams;
	}

	public void setPathParams(String pathParams) {
		this.pathParams = pathParams;
	}

	public String getQueryParams() {
		return queryParams;
	}

	public void setQueryParams(String queryParams) {
		this.queryParams = queryParams;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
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
}
