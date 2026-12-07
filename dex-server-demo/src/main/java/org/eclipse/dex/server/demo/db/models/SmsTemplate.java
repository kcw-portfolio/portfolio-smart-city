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
@Table(name = "sms_template")
public class SmsTemplate {
    @Transient
    public static String DEFAULT_ORDER_STRING = "seq:desc";

    @Transient
    public static String DEFAULT_FILTER_ALL = "seq,id,name,descript,subject,body,note,inserted,updated";
    
    @Transient
    public static String DEFAULT_FILTER = "seq,inserted,updated";

    @Id
//    @SequenceGenerator(name = "sms_template_seq", sequenceName = "sms_template_seq", allocationSize = 1)
//    @GeneratedValue(strategy = GenerationType.AUTO, generator = "sms_template_seq")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

    @Column(unique = true, nullable = false)
    private String id;

    @Column
    private String name;

    @Column
    private String descript;

    @Column
    private String subject;

    @Column
    private String body;

    @Column
    private String note;

    @Column(columnDefinition = "int default 1")
    private Integer useClass;

//    @Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE default (now() at time zone 'Asia/Seoul')", insertable = false)
	@Column(columnDefinition = "TIMESTAMP default now()", insertable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
    private Date inserted;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = JsonFormatUtil.PATTERN, timezone = JsonFormatUtil.TIMEZONE)
    private Date updated;
    
    public SmsTemplate() {}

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescript() {
        return descript;
    }

    public void setDescript(String descript) {
        this.descript = descript;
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
}
