package org.eclipse.dex.server.demo.smartcity.base.repositories;

import static java.util.Objects.nonNull;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.Mg;
import org.eclipse.dex.server.demo.utils.DatePeriod;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface StatisticsRepository extends DefaultQuery<Mg>, SessionFactoryAccessable {

	final Logger LOG = LoggerFactory.getLogger(StatisticsRepository.class);

	public default JSONObject findStatistics(SearchParam searchParam, User user) {

		//		List<Object> json = null;
		JSONObject jsonObject = new JSONObject();

		String queryString = null;
		String queryString2 = null;

		String[] target = null;
		String[] keyword = null;

		if (searchParam == null) {
			throw new GwanakException(Response.Status.BAD_REQUEST, "condition none");
		}

		Session session = HibernateUtil.getSession();

		try {
			String period = searchParam.getPeriod();
			String unit = "";

			Long userLevelId = user.getLevel().getId();
			String[] permissions = user.getPermissions();
			String permissionId = "";

			if (userLevelId < 900) {
				if (permissions != null) {
					for (String permit : permissions) {
						String permitId = permit;
						if (permitId != null) {
							if (permitId.contains("events/")) {
								permissionId += permitId.split("/")[1] + ";";
							}
						}
					}

					List<String> permissionIdList = Arrays.asList(permissionId.substring(0, permissionId.length() - 1).split(";")).stream().distinct().collect(Collectors.toList());
					List<String> resultList = new ArrayList<>();
					if(searchParam.getTarget() != null && searchParam.getKeyword() != null) {
						for(String str : searchParam.getKeyword()) {
							if(permissionIdList.contains(str)) {
								resultList.add(str);
							}
						}
					}
					
					if(resultList.isEmpty()) {
						resultList = permissionIdList;
					}
					
					permissionId = String.join(";", resultList);

					// 관리자 계정이 아닌경우 서치 파라미터 조작
					String targetString = "";
					for (int i = 0; i < resultList.size(); i++) {
						targetString += "^serviceType;";
					}
					targetString = targetString.substring(0, targetString.length() - 1);

					String keywordString = permissionId;
					Integer index = null;

					if (searchParam.getRawTarget() != null) {
						if (Arrays.stream(searchParam.getTarget()).anyMatch("serviceType"::equals)) {
							List<String> list = Arrays.stream(searchParam.getTarget()).collect(Collectors.toList());
							index = list.indexOf("serviceType");
							list.remove((int) index);
							String arr = list.size() == 0 ? null : String.join(";", list);
							searchParam.setRawTarget(arr);
						}

					}

					if (searchParam.getRawKeyword() != null) {
						if (index != null) {
							List<String> list = Arrays.stream(searchParam.getKeyword()).collect(Collectors.toList());
							list.remove((int) index);
							String arr = list.size() == 0 ? null : String.join(";", list);
							searchParam.setRawKeyword(arr);
						}
					}

					targetString = targetString + (searchParam.getRawTarget() == null ? "" : (";" + searchParam.getRawTarget()));
					searchParam.setTarget(targetString.split(";"));

					keywordString = keywordString + (searchParam.getRawKeyword() == null ? "" : (";" + searchParam.getRawKeyword()));
					searchParam.setKeyword(keywordString.split(";"));

					target = searchParam.getTarget();
					keyword = searchParam.getKeyword();

				}
			}
			if (period != null) {

				SimpleDateFormat dateFormat;

				DatePeriod datePeriod = new DatePeriod(period);
				unit = datePeriod.getUnit();

				dateFormat = new SimpleDateFormat("yyyy-MM-dd");

				String from_date = datePeriod.getStartDate();
				String to_date = datePeriod.getEndDate();

				Date to_next_date = dateFormat.parse(to_date);
				Calendar to_date_next = Calendar.getInstance();
				to_date_next.setTime(to_next_date);
				to_date_next.add(Calendar.DATE, 1);

				String to_plus_date = dateFormat.format(to_date_next.getTime());

				JSONArray dataset = new JSONArray();

				List<String> dateArray = new ArrayList<String>(Arrays.asList("분류"));
				List<String> dateRealArray = new ArrayList<String>(Arrays.asList("분류"));

				String[] e112A = null;
				String[] e112B = null;
				String[] e119F = null;
				String[] eDSC = null;
				String[] eDUC = null;

				switch (unit) {
				case "year":
					queryString = "select service_type, " + "substring_index(substring_index(inserted,' ', 1), '-', 1) as date, " + "count(service_type) as count	from er_event " + "where inserted >= '" + from_date + "' and inserted < '" + to_plus_date + "' group by CONCAT(date, service_type)";
					queryString2 = "select 'DUC' as service_type, substring_index(substring_index(inserted,' ', 1), '-', 3) as date, count(*) as count from ( "
						    +" select inserted from eli_foa_forest_map "
						    +" union all "
						    +" select inserted from eli_hrf_rfhr "
						    +" union all "
						    +" select inserted from eli_khc_acc "
						    +" union all "
						    +" select inserted from eli_kma_aws_10m "
						    +" union all "
						    +" select inserted from eli_kma_dfs_shrt "
						    +" union all "
						    +" select inserted from eli_kma_earth_infm "
						    +" union all "
						    +" select inserted from eli_kma_inform "
						    +" union all "
						    +" select inserted from eli_nem_emre "
						    +" union all "
						    +" select inserted from eli_nem_firs "
						    +" union all "
						    +" select inserted from eli_rtsa_occurid "
						    +" ) as result where inserted >= '" + from_date + "' and inserted < '" + to_plus_date + "' group by date order by date" ;
					
					dateFormat = new SimpleDateFormat("yyyy");

					Date from_year_date = dateFormat.parse(from_date);
					Date to_year_date = dateFormat.parse(to_date);

					Calendar from_year_cal = Calendar.getInstance();
					Calendar to_year_cal = Calendar.getInstance();

					from_year_cal.setTime(from_year_date);
					to_year_cal.setTime(to_year_date);

					String from_year = dateFormat.format(from_year_cal.getTime());
					String to_year = dateFormat.format(to_year_cal.getTime());

					int i = 0;

					if (from_year.equals(to_year)) {
						Integer year = Integer.parseInt(to_year);
						dateArray.add(String.valueOf(year) + "년");
						dateRealArray.add(from_year);
					} else {
						while (!from_year.equals(to_year)) {
							Integer year = Integer.parseInt(from_year);
							dateArray.add(String.valueOf(year) + "년");
							dateRealArray.add(from_year);
							from_year_cal.add(Calendar.YEAR, 1);
							from_year = dateFormat.format(from_year_cal.getTime());
							i++;
						}
						Integer year = Integer.parseInt(from_year);
						dateArray.add(String.valueOf(year) + "년");
						dateRealArray.add(from_year);
					}
					break;
				case "month":
					queryString = "select service_type, " + "substring_index(substring_index(inserted,' ', 1), '-', 2) as date, " + "count(service_type) as count	from er_event " + "where inserted >= '" + from_date + "' and inserted < '" + to_plus_date + "' group by CONCAT(date, service_type)";
					queryString2 = "select 'DUC' as service_type, substring_index(substring_index(inserted,' ', 1), '-', 2) as date, count(*) as count from ( "
						    +" select inserted from eli_foa_forest_map "
						    +" union all "
						    +" select inserted from eli_hrf_rfhr "
						    +" union all "
						    +" select inserted from eli_khc_acc "
						    +" union all "
						    +" select inserted from eli_kma_aws_10m "
						    +" union all "
						    +" select inserted from eli_kma_dfs_shrt "
						    +" union all "
						    +" select inserted from eli_kma_earth_infm "
						    +" union all "
						    +" select inserted from eli_kma_inform "
						    +" union all "
						    +" select inserted from eli_nem_emre "
						    +" union all "
						    +" select inserted from eli_nem_firs "
						    +" union all "
						    +" select inserted from eli_rtsa_occurid "
						    +" ) as result where inserted >= '" + from_date + "' and inserted < '" + to_plus_date + "' group by date order by date" ;
					
					dateFormat = new SimpleDateFormat("yyyy-MM");

					Date from_month_date = dateFormat.parse(from_date);
					Date to_month_date = dateFormat.parse(to_date);

					Calendar from_cal = Calendar.getInstance();
					Calendar to_cal = Calendar.getInstance();

					from_cal.setTime(from_month_date);
					to_cal.setTime(to_month_date);

					String from_month = dateFormat.format(from_cal.getTime());
					String to_month = dateFormat.format(to_cal.getTime());

					int j = 0;

					if (from_month.equals(to_month)) {
						Integer month = Integer.parseInt(from_month.split("-")[1]);
						dateArray.add(String.valueOf(month) + "월");
						dateRealArray.add(from_month);
					} else {
						while (!from_month.equals(to_month)) {
							Integer month = Integer.parseInt(from_month.split("-")[1]);
							dateArray.add(String.valueOf(month) + "월");
							dateRealArray.add(from_month);
							from_cal.add(Calendar.MONTH, 1);
							from_month = dateFormat.format(from_cal.getTime());
							j++;
						}
						Integer month = Integer.parseInt(from_month.split("-")[1]);
						dateArray.add(String.valueOf(month) + "월");
						dateRealArray.add(from_month);
					}
					break;
				case "date":
					dateFormat = new SimpleDateFormat("yyyy-MM-dd");

					Date from_day_date = dateFormat.parse(from_date);
					Date to_day_date = dateFormat.parse(to_date);

					Calendar from_day_cal = Calendar.getInstance();
					Calendar to_day_cal = Calendar.getInstance();

					from_day_cal.setTime(from_day_date);
					to_day_cal.setTime(to_day_date);

					String from_day = dateFormat.format(from_day_cal.getTime());
					String to_day = dateFormat.format(to_day_cal.getTime());

					queryString = "select service_type, " + "substring_index(substring_index(inserted,' ', 1), '-', 3) as date, " + "count(service_type) as count from er_event " + "where inserted >= '" + from_date + "' and inserted < '" + to_plus_date + "' group by CONCAT(date, service_type)";
					queryString2 = "select 'DUC' as service_type, substring_index(substring_index(inserted,' ', 1), '-', 3) as date, count(*) as count from ( "
						    +" select inserted from eli_foa_forest_map "
						    +" union all "
						    +" select inserted from eli_hrf_rfhr "
						    +" union all "
						    +" select inserted from eli_khc_acc "
						    +" union all "
						    +" select inserted from eli_kma_aws_10m "
						    +" union all "
						    +" select inserted from eli_kma_dfs_shrt "
						    +" union all "
						    +" select inserted from eli_kma_earth_infm "
						    +" union all "
						    +" select inserted from eli_kma_inform "
						    +" union all "
						    +" select inserted from eli_nem_emre "
						    +" union all "
						    +" select inserted from eli_nem_firs "
						    +" union all "
						    +" select inserted from eli_rtsa_occurid "
						    +" ) as result where inserted >= '" + from_date + "' and inserted < '" + to_plus_date + "' group by date order by date" ;
					
					int k = 0;

					if (from_day.equals(to_day)) {

						Integer day = Integer.parseInt(from_day.split("-")[2]);
						dateArray.add(String.valueOf(day) + "일");
						dateRealArray.add(from_day);
					} else {

						while (!from_day.equals(to_day)) {
							Integer day = Integer.parseInt(from_day.split("-")[2]);
							dateArray.add(String.valueOf(day) + "일");
							dateRealArray.add(from_day);
							from_day_cal.add(Calendar.DATE, 1);
							from_day = dateFormat.format(from_day_cal.getTime());
							k++;
						}
						Integer day = Integer.parseInt(from_day.split("-")[2]);
						dateArray.add(String.valueOf(day) + "일");
						dateRealArray.add(from_day);
					}
					break;
				default:
					return null;
				}

				List<Object[]> result = session.createNativeQuery(queryString).getResultList();
				List<Object[]> result2 = session.createNativeQuery(queryString2).getResultList();
				
				if(nonNull(result2)) {
					for(Object[] obj : result2) {
						result.add(obj);
					}
				}
				
				List<Object[]> o119 = new ArrayList<Object[]>();
				List<Object[]> a112 = new ArrayList<Object[]>();
				List<Object[]> b112 = new ArrayList<Object[]>();
				List<Object[]> dsc = new ArrayList<Object[]>();
				List<Object[]> duc = new ArrayList<Object[]>();
				
				if(nonNull(result)) {
					for(Object[] obj : result) {
						if (obj[0].equals("112A")) {
							a112.add(obj);
						} else if (obj[0].equals("112B")) {
							b112.add(obj);
						} else if (obj[0].equals("119F")) {
							o119.add(obj);
						} else if (obj[0].equals("DSC")) {
							dsc.add(obj);
						} else if (obj[0].equals("DUC")) {
							duc.add(obj);
						}
					}
				}
				
				int size = dateRealArray.size();
				String[] t1_112a = new String[size];
				String[] t1_112b = new String[size];
				String[] t1_119 = new String[size];
				String[] t1_dsc = new String[size];
				String[] t1_duc = new String[size];
				
				Arrays.fill(t1_112a, "0");
				Arrays.fill(t1_112b, "0");
				Arrays.fill(t1_119, "0");
				Arrays.fill(t1_dsc, "0");
				Arrays.fill(t1_duc, "0");
				
				for (int i=0; i<size; i++) {
					for (Object[] item: a112) {
						String date = (String) item[1];
						BigInteger count = (BigInteger) item[2];
						if (dateRealArray.get(i).equals(date)) {
							t1_112a[i] = String.valueOf(count);
							break;
						}
					}
					for (Object[] item: b112) {
						String date = (String) item[1];
						BigInteger count = (BigInteger) item[2];
						if (dateRealArray.get(i).equals(date)) {
							t1_112b[i] = String.valueOf(count);
							break;
						}
					}
					for (Object[] item: o119) {
						String date = (String) item[1];
						BigInteger count = (BigInteger) item[2];
						if (dateRealArray.get(i).equals(date)) {
							t1_119[i] = String.valueOf(count);
							break;
						}
					}
					for (Object[] item: dsc) {
						String date = (String) item[1];
						BigInteger count = (BigInteger) item[2];
						if (dateRealArray.get(i).equals(date)) {
							t1_dsc[i] = String.valueOf(count);
							break;
						}
					}
					for (Object[] item: duc) {
						String date = (String) item[1];
						BigInteger count = (BigInteger) item[2];
						if (dateRealArray.get(i).equals(date)) {
							t1_duc[i] = String.valueOf(count);
							break;
						}
					}
				}
				
//				System.out.println(Arrays.toString(t1_112a));
//				System.out.println(Arrays.toString(t1_112b));
//				System.out.println(Arrays.toString(t1_119));
//				System.out.println(Arrays.toString(t1_dsc));
//				System.out.println(Arrays.toString(t1_duc));
				
				t1_112a[0] = "112 긴급출동 지원";
				t1_112b[0] = "112 종합상황실 긴급영상 지원";
				t1_119[0] = "119 긴급출동 지원";
				t1_dsc[0] = "사회적 약자 지원";
				t1_duc[0] = "긴급재난상황 지원";
				
				e112A = t1_112a;
				e112B = t1_112b;
				e119F = t1_119;
				eDSC = t1_dsc;
				eDUC = t1_duc;
				

				String[] mainArray = dateArray.toArray(new String[dateArray.size()]);

				dataset.add(mainArray);

				if (userLevelId >= 900) {
					dataset.add(e112A);
					dataset.add(e112B);
					dataset.add(e119F);
					dataset.add(eDSC);
					dataset.add(eDUC);

				} else {
					for (String str : keyword) {
						switch (str) {
						case "112A":
							dataset.add(e112A);
							break;
						case "112B":
							dataset.add(e112B);
							break;
						case "119F":
							dataset.add(e119F);
							break;
						case "DSC":
							dataset.add(eDSC);
							break;
						case "DUC":
							dataset.add(eDUC);
							break;
						}
					}
				}

				jsonObject.put("dataset", dataset);
			}

		} catch (

		Exception e) {
			e.printStackTrace();
		} finally {
			session.close();
		}

		return jsonObject;
	}

}
