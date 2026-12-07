package org.eclipse.dex.server.demo.db.models;
import static java.util.Objects.nonNull;

import java.util.Arrays;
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
@Table(name = "sms_form")
public class SmsForm {
	private static final Logger LOG = LoggerFactory.getLogger(SmsForm.class);


	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,receivers,token,subject,body,user";

	@Id
//	@SequenceGenerator(name = "sms_form_seq", sequenceName = "sms_form_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "sms_form_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column
	private String receivers;

//	@Column(nullable = false, unique = true)
//	private String token;
	@Column
	private String user;

	@Column
	private String subject;

	@Column(nullable = false)
	private String body;

	@Column
	private String note;

	@Column(columnDefinition = "int default 1")
	private Integer useClass;

//	@Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')")
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date inserted;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
	private Date updated;

	public SmsForm() {
	}

	public SmsForm(Long seq, String receivers, String subject, String body, String note, Integer useClass,
			Date inserted, Date updated) {
		super();
		this.seq = seq;
		this.receivers = receivers;
		this.subject = subject;
		this.body = body;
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

	public String getReceivers() {
		return receivers;
	}

	public void setReceivers(String receivers) {
		this.receivers = receivers;
	}

//	public String getToken() {
//		return token;
//	}
//
//	public void setToken(String token) {
//		this.token = token;
//	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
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
	
	//user 삽입
	public String getUser() {
		return this.user;
	}
	
	public void setUser(String user) {
		this.user = user;
	}

	@Override
	public String toString() {
		return "SmsForm [seq=" + seq + ", receivers=" + receivers + ", user=" + user + ", subject=" + subject + ", body=" + body + ", note=" + note + ", useClass=" + useClass + ", inserted=" + inserted + ", updated=" + updated + "]";
	}


	public static class SmsFormRequest {

		public static String DEFAULT_FILTER = "seq,to,token,subject,body,inserted,updated";

		private Long seq;

		private String[] to;

		private String receivers;

//		private String token;

		private String subject;

		private String body;

		private String note;

		private Integer useClass;
		
		private String[] user;

		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date inserted;

		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date updated;
		
		public String getUser() {
			if(nonNull(user)) {
				String temp = String.join(",", user);
				return temp;
			} else {
				return null;
			}
		}
		
		public void setUser(String[] user) {
			this.user = user;
		}

		public void setUser(String user) {
			if(nonNull(user)) {
				this.user = user.trim().split(",");
			} else {
				this.user = null;
			}
		}

		public Long getSeq() {
			return seq;
		}

		public void setSeq(Long seq) {
			this.seq = seq;
		}

		public String getTo() {
			if(nonNull(to)) {
				String temp = Arrays.deepToString(to);
				return temp.substring(1, temp.length()-1);
			} else {
				return null;
			}
		}

		public void setTo(String[] to) {
			if(nonNull(to)) {
				for (int i = 0; i < to.length; i++) {
					to[i] = to[i].replace('-', ' ').trim();
				}
				this.to = to;
			} else {
				this.to = null;
			}

		}

		public void setTo(String to) {
			if(nonNull(to)) {
				this.to = to.split(",");
			} else {
				this.to = null;
			}
		}


		public String getReceivers() {
			return receivers;
		}

		public void setReceivers(String receivers) {
			this.receivers = receivers;
		}

//		public String getToken() {
//			return token;
//		}
//
//		public void setToken(String token) {
//			this.token = token;
//		}

		public String getSubject() {
			return subject;
		}

		public void setSubject(String subject) {
			this.subject = subject;
		}

		public String getBody() {
			return body;
		}

		public void setBody(String body) {
			this.body = body;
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

		public SmsFormRequest(Long seq, String[] to, String subject, String body, String[] user, Date inserted, Date updated) {
			this.seq = seq;
			this.to = to;
			this.subject = subject;
			this.body = body;
			this.user = user;
			this.inserted = inserted;
			this.updated = updated;
		}

		public SmsFormRequest() {
		}

	}

	public static class SmsFormResponse {

		public static String DEFAULT_FILTER = "seq,to,token,subject,body,inserted,updated";

		private Long seq;

		private String[] to;

		private String receivers;

//		private String token;

		private String subject;

		private String body;

		private String note;

		private Integer useClass;

		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date inserted;

		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
		private Date updated;

		public Long getSeq() {
			return seq;
		}

		public void setSeq(Long seq) {
			this.seq = seq;
		}

//		public String[] getTo() {
//			return to;
//		}

		public String getTo() {
			if(nonNull(to)) {
				String temp = Arrays.deepToString(to);
				return temp.substring(1, temp.length()-1);
			} else {
				return null;
			}
		}
		
		public void setTo(String[] to) {
			if(nonNull(to)) {
				for (int i = 0; i < to.length; i++) {
					to[i] = to[i].replace('-', ' ').trim();
				}
				this.to = to;
			} else {
				this.to = null;
			}

		}

		public void setTo(String to) {
			if(nonNull(to)) {
				this.to = to.split(",");
			} else {
				this.to = null;
			}
		}

		public String getReceivers() {
			return receivers;
		}

		public void setReceivers(String receivers) {
			this.receivers = receivers;
		}

//		public String getToken() {
//			return token;
//		}
//
//		public void setToken(String token) {
//			this.token = token;
//		}

		public String getSubject() {
			return subject;
		}

		public void setSubject(String subject) {
			this.subject = subject;
		}

		public String getBody() {
			return body;
		}

		public void setBody(String body) {
			this.body = body;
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

		public SmsFormResponse(Long seq, String[] to, String subject, String body, Date inserted, Date updated) {
			this.seq = seq;
			this.to = to;
			this.subject = subject;
			this.body = body;
			this.body = body;
			this.inserted = inserted;
			this.updated = updated;
		}

		public SmsFormResponse() {
		}

	}

}
