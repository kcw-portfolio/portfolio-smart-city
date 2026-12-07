package org.eclipse.dex.server.demo.db.models;

import static java.util.Objects.nonNull;

import java.util.Arrays;
import java.util.Date;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.dex.server.demo.model.Dataset;
import org.eclipse.dex.server.demo.utils.JsonFormatUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "sms")
public class Sms {

	private static final Logger LOG = LoggerFactory.getLogger(Sms.class);

	@Transient
	public static String DEFAULT_ORDER_STRING = "seq:desc";

	@Transient
	public static String DEFAULT_FILTER = "seq,senderId,resultId,to,subject,body,success,fail,inserted";

	@Id
//	@SequenceGenerator(name = "sms_seq", sequenceName = "sms_seq", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "sms_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long seq;

	@Column(nullable = false)
	private String senderId;

	@Column
	private String resultId;

	@Column
	private String receivers;

	@Column
	private String subject;

	@Column(nullable = false)
	private String body;

	@Column
	private Integer success;

	@Column
	private Integer fail;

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

	public Long getSeq() {
		return seq;
	}

	public void setSeq(Long seq) {
		this.seq = seq;
	}

	public String getSenderId() {
		return senderId;
	}

	public void setSenderId(String senderId) {
		this.senderId = senderId;
	}

	public String getResultId() {
		return resultId;
	}

	public void setResultId(String resultId) {
		this.resultId = resultId;
	}

	public String getReceivers() {
		return receivers;
	}

	public void setReceivers(String receivers) {
		this.receivers = receivers;
	}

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

	public Integer getSuccess() {
		return success;
	}

	public void setSuccess(Integer success) {
		this.success = success;
	}

	public Integer getFail() {
		return fail;
	}

	public void setFail(Integer fail) {
		this.fail = fail;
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

	public Sms(String senderId, String resultId, String receivers, String subject, String body, Integer success, Integer fail, Date inserted) {
		this.senderId = senderId;
		this.resultId = resultId;
		this.receivers = receivers;
		this.subject = subject;
		this.body = body;
		this.success = success;
		this.fail = fail;
		this.inserted = inserted;
	}

	public Sms() {
	}

	public static class SmsRequest {
		
		public static String DEFAULT_FILTER = "seq,senderId,resultId,to,subject,body,success,fail,inserted";
		
		private Long seq;
		
		private String senderId;
		
		private String resultId;
		
		private Integer success;
		
		private Integer fail;

		private String template;

		private String[] to;

		private String subject;

		private String body;
		
		private String[] user;

		private Map<String, String> arguments;

		private Long form;

		private String msg_type;

		private String destination;

		private String rdate;

		private String rtime;

		private String testmode_yn;
		
		//상황전파
		private String type;
		
		private Dataset dataset;
		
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

		public String getSenderId() {
			return senderId;
		}

		public void setSenderId(String senderId) {
			this.senderId = senderId;
		}

		public String getResultId() {
			return resultId;
		}

		public void setResultId(String resultId) {
			this.resultId = resultId;
		}

		public Integer getSuccess() {
			return success;
		}

		public void setSuccess(Integer success) {
			this.success = success;
		}

		public Integer getFail() {
			return fail;
		}

		public void setFail(Integer fail) {
			this.fail = fail;
		}

		public String getTemplate() {
			return template;
		}

		public void setTemplate(String template) {
			this.template = template;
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

		public Map<String, String> getArguments() {
			return arguments;
		}

		public void setArguments(Map<String, String> arguments) {
			this.arguments = arguments;
		}

		public Long getForm() {
			return form;
		}

		public void setForm(Long form) {
			this.form = form;
		}

		public String getMsg_type() {
			return msg_type;
		}

		public void setMsg_type(String msg_type) {
			this.msg_type = msg_type;
		}

		public String getDestination() {
			return destination;
		}

		public void setDestination(String destination) {
			this.destination = destination;
		}

		public String getRdate() {
			return rdate;
		}

		public void setRdate(String rdate) {
			this.rdate = rdate;
		}

		public String getRtime() {
			return rtime;
		}

		public void setRtime(String rtime) {
			this.rtime = rtime;
		}

		public String getTestmode_yn() {
			return testmode_yn;
		}

		public void setTestmode_yn(String testmode_yn) {
			this.testmode_yn = testmode_yn;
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
		
		
		//  상황전파
		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		public Dataset getDataset() {
			return dataset;
		}

		public void setDataset(Dataset dataset) {
			this.dataset = dataset;
		}

		public SmsRequest() {};

		public SmsRequest(Long seq, String senderId, String resultId, String[] to, String subject, String body, Integer success, Integer fail, Date inserted, Date updated) {
			this.seq = seq;
			this.senderId = senderId;
			this.resultId = resultId;
			this.to = to;
			this.subject = subject;
			this.body = body;
			this.success = success;
			this.fail = fail;
			this.inserted = inserted;
			this.updated = updated;
		}

		@Override
		public String toString() {
			return "SmsRequest [seq=" + seq + ", senderId=" + senderId + ", resultId=" + resultId + ", success=" + success + ", fail=" + fail + ", template=" + template + ", to=" + Arrays.toString(to) + ", subject=" + subject + ", body=" + body + ", user=" + Arrays.toString(user) + ", arguments=" + arguments + ", form=" + form + ", msg_type=" + msg_type + ", destination=" + destination + ", rdate=" + rdate + ", rtime=" + rtime + ", testmode_yn=" + testmode_yn + ", inserted=" + inserted
					+ ", updated=" + updated + "]";
		}
		
		

	}

	public static class SmsResponse {

		private Integer success;
		private Integer fail;

		public Integer getSuccess() {
			return success;
		}

		public void setSuccess(Integer success) {
			this.success = success;
		}

		public Integer getFail() {
			return fail;
		}

		public void setFail(Integer fail) {
			this.fail = fail;
		}
	}
	
	public static class AvailableResponse {

	    private Integer sms;
	    private Integer mms;

	    public Integer getSms() {
	        return sms;
	    }

	    public void setSms(Integer sms) {
	        this.sms = sms;
	    }

	    public Integer getMms() {
	        return mms;
	    }

	    public void setMms(Integer mms) {
	        this.mms = mms;
	    }
	    
	}


}
