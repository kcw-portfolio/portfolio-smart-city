package org.eclipse.dex.server.demo.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DatePeriod {
	Date begin;
	Date end;
	
	String startDate;
	String endDate;
	
	public DatePeriod(String periodString) throws ParseException {
//		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		
		String[] devide = periodString.split("~");
		
		startDate = devide[0];
		endDate = devide[1];
		
		begin = format.parse(startDate);
		end = format.parse(endDate);
	}
	
	public String getUnit() {
		return Dates.getPeriodUnit(begin, end);
	}

	public Date getBegin() {
		return begin;
	}

	public void setBegin(Date begin) {
		this.begin = begin;
	}

	public Date getEnd() {
		return end;
	}

	public void setEnd(Date end) {
		this.end = end;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getEndDate() {
		return endDate;
	}

	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}
	
	
	
}