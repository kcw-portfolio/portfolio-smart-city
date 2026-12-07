package org.eclipse.dex.server.demo.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Dates {

	static Map<String, Long> unitCondition = new HashMap<String, Long>() {
		{
			put("year", 2 * 365 * 24 * 60 * 60L);
			put("month", 6 * 30 * 24 * 60 * 60L);
			put("date", 20 * 24 * 60 * 60L);
			put("hour", 24 * 60 * 60L);
			put("minute", 30 * 60L);
		}
	};

	public static String getPeriodUnit(String begin, String end) throws ParseException {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

		Date startDate = format.parse(begin);
		Date endDate = format.parse(end);

		return Dates.getPeriodUnit(startDate, endDate);
	}

	public static String getPeriodUnit(Date begin, Date end) {
		return Dates.getPeriodUnit(begin.getTime(), end.getTime());
	}

	public static String getPeriodUnit(Long begin, Long end) {
		long diffSecond = (end - begin) / 1000;
		
		Iterator<String> keys = unitCondition.keySet().iterator();
		
		while(keys.hasNext()) {
			String key = keys.next();
			Long condition = unitCondition.get(key);
			if(condition >= diffSecond) {
				return key;
			}
		}
		return "none";
	}

}
