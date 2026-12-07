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
@Table(name="connect_history")
public class UserActivateHistories {
	
	//기본 정렬 칼럼 지정
		@Transient
		public static String DEFAULT_ORDER_STRING = "seq:desc";

		@Transient
		public static String DEFAULT_FILTER = "seq,userId,userName,userExtra,os,osVersion,browser,browserVersion,ip,inserted,updated";
		
		@Id
//	    @SequenceGenerator(name = "user_history_seq", sequenceName = "user_history_seq", allocationSize = 1)
//	    @GeneratedValue(strategy = GenerationType.AUTO, generator = "user_history_seq")    
		@GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long seq;
		
		@Column(length=50)
		private String userId;

		@Column(length=100)
		private String userName;
		
		@Column
		private String userExtra;
		
		@Column
		private String os;
		
		@Column
		private String osVersion;
		
		@Column
		private String browser;
		
		@Column
		private String browserVersion;
		
		@Column
		private String ip;
		
		@Column
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
		private Date inserted;
		
//		@Column
//		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone=JsonFormatUtil.TIMEZONE)
//		private Date updated;

		public Long getSeq() {
			return seq;
		}

		public void setSeq(Long seq) {
			this.seq = seq;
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

		public String getBrowser() {
			return browser;
		}

		public void setBrowser(String browser) {
			this.browser = browser;
		}

		public String getOsVersion() {
			return osVersion;
		}

		public void setOsVersion(String osVersion) {
			this.osVersion = osVersion;
		}

		public String getBrowserVersion() {
			return browserVersion;
		}

		public void setBrowserVersion(String browserVersion) {
			this.browserVersion = browserVersion;
		}

		public String getIp() {
			return ip;
		}

		public void setIp(String ip) {
			this.ip = ip;
		}

		public Date getInserted() {
			return inserted;
		}

		public void setInserted(Date inserted) {
			this.inserted = inserted;
		}

//		public Date getUpdated() {
//			return updated;
//		}

//		public void setUpdated(Date updated) {
//			this.updated = updated;
//		}
		
		

}
