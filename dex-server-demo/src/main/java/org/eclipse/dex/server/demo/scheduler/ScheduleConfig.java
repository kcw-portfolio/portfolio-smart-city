package org.eclipse.dex.server.demo.scheduler;

import java.lang.Object;

public class ScheduleConfig {
	
	private int seq;	
		
	private String name;
	
	private String schedulingExpressionDeleteFile;	
		
	private String type;	
	
	private Object object;
	
	private String note;
	
	private Integer useClass;

	public ScheduleConfig() {
		
	}
	
	public ScheduleConfig(int seq, String name, String schedulingExpressionDeleteFile, String type, String note,Integer useClass) {
		super();	
		this.seq=seq;
		this.name=name;
		this.schedulingExpressionDeleteFile=schedulingExpressionDeleteFile;
		this.type=type;		
		this.note=note;
		this.useClass=useClass;
	}
	
	public int getSeq() {
		return seq;
	}

	public void setSeq(int seq) {
		this.seq = seq;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSchedulingExpressionDeleteFile() {
		return schedulingExpressionDeleteFile;
	}

	public void setSchedulingExpressionDeleteFile(String schedulingExpressionDeleteFile) {
		this.schedulingExpressionDeleteFile = schedulingExpressionDeleteFile;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}
	
	public Object getObject() {
		return object;
	}

	public void setObject(Object object) {
		this.object = object;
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

	
}
