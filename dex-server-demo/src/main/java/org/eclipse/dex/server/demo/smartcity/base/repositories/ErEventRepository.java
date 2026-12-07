package org.eclipse.dex.server.demo.smartcity.base.repositories;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.lang.reflect.Type;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.ArrayUtils;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.repositories.HierarchyItemRepository;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent.ErEventDto;
import org.eclipse.dex.server.demo.smartcity.module.util.Util;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.MappingUtils;
import org.eclipse.dex.server.demo.utils.ModelMapperUtils;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.json.simple.JSONArray;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("rawtypes")
public interface ErEventRepository extends DefaultQuery<ErEvent>, SessionFactoryAccessable {

	static final Logger LOG = LoggerFactory.getLogger(ErEventRepository.class);

	public ResultDataTable findAll(SearchParam searchParam);

	public ErEvent<?> findOneByseq(Long seq);

	public void deleteBySeq(long parseLong);

	public default ResultDataTable findNewAll(SearchParam searchParam, User user) {

		Session session = HibernateUtil.getSession();

		ResultDataTable rd = new ResultDataTable();

		List<ErEvent> eventList = new ArrayList<>();

		JSONArray json = new JSONArray();

		ErEventDto dest = null;

		String orSearchQuery = "";
		String andSearchQuery = "";
		String totalSearchQuery = "";

		if (searchParam != null) {
			Map<String, String> originTarget = new HashMap<String, String>() {
				/**
				* 
				*/
				private static final long serialVersionUID = 1L;

				{
					put("seq", "seq");
					put("eventStatus", "event_status");
					put("eventType", "event_type");
					put("eventYmdhms", "event_ymdhms");
					put("inserted", "inserted");
					put("insertedId", "inserted_id");
					put("insertedIp", "inserted_ip");
					put("note", "note");
					put("serviceId", "service_id");
					put("serviceType", "service_type");
					put("updated", "updated");
					put("updatedId", "updated_id");
					put("updatedIp", "updated_ip");
					put("useClass", "useClass");
					put("userId", "user_id");
					put("ocNo", "ocNo");
					// 상황전파
					put("spreadId", "spread_id");
					put("spreadInserted", "spread_inserted");
					put("spreadTel", "spread_tel");
					put("spreadWhether", "spread_whether");
				}
			};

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
					if (searchParam.getTarget() != null && searchParam.getKeyword() != null) {
						for (String str : searchParam.getKeyword()) {
							if (permissionIdList.contains(str)) {
								resultList.add(str);
							}
						}
					}

					if (resultList.isEmpty()) {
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

				}
			}

			String[] target = searchParam.getTarget();
			String[] keyword = searchParam.getKeyword();
			String realKeyword = "";
			//			LOG.info("target : " + String.join(";", searchParam.getTarget()) + " , keyword : " + String.join(";", searchParam.getKeyword()));

			// 이벤트 종류 참조
			HierarchyItemRepository hRepository = RepositoryInterceptor.generateRepository(HierarchyItemRepository.class);
			List<Long> depth = Arrays.asList(ArrayUtils.toObject(new long[] { 0 }));

			ResultDataTable eList = hRepository.findAllByIdOfHierarchyGroupAndDepthIn("events", depth, null);
			List<HierarchyItem> hItem = (List<HierarchyItem>) eList.getData();
			List<String> nameList = hItem.stream().filter(x -> nonNull(x.getAddress())).map(x -> x.getAddress()).collect(Collectors.toList());

			String nameQuery = "";

			for (int a = 0; a < nameList.size(); a++) {
				if (a == 0) {
					nameQuery = " and (service_type = '" + nameList.get(a) + "' ";
				} else {
					nameQuery += " or service_type = '" + nameList.get(a) + "' ";
				}
			}

			if (!nameQuery.equals("")) {
				nameQuery += " ) order by service_type";
			}

			//			String condition = "";

			//			for (int i = 0; i < nameList.size(); i++) {
			//				if (i == 0) {
			//					if (nameList.get(i).equals("112A")) {
			//						condition = " where service_id in (( select service_id from er_event where service_type = '112A' and event_status <> 4)) ";
			//					} else {
			//						condition = " where service_id in (( select service_id from er_event where service_type = '"
			//								+ nameList.get(i) + "' and event_status <> 2)) ";
			//					}
			//				} else {
			//					if (nameList.get(i).equals("112A")) {
			//						condition += " or service_id in (( select service_id from er_event where service_type = '112A' and event_status <> 4)) ";
			//					} else {
			//						condition += " or service_id in (( select service_id from er_event where service_type = '"
			//								+ nameList.get(i) + "' and event_status <> 2)) ";
			//					}
			//				}
			//			}

			if (target != null && keyword != null) {
				for (int i = 0; i < target.length; i++) {
					if (target[i].contains("^")) {
						if (keyword[i].contains("!")) {
							realKeyword = keyword[i].replace("!", "");
							orSearchQuery += (orSearchQuery == "" ? " " : " or ") + originTarget.get(target[i].substring(1).trim()) + " <> " + realKeyword + " ";
						} else {
							orSearchQuery += (orSearchQuery == "" ? " " : " or ") + originTarget.get(target[i].substring(1).trim()) + " like '%" + keyword[i] + "%' ";
						}
					} else {
						LOG.info("target : " + target[i]);
						LOG.info("target : " + keyword[i]);
						if (keyword[i].contains("!")) {
							realKeyword = keyword[i].replace("!", "");
							andSearchQuery += (orSearchQuery.equals("") && andSearchQuery.equals("") ? " " : " and ") + originTarget.get(target[i]) + " <> " + realKeyword + " ";
						} else {
							andSearchQuery += (orSearchQuery.equals("") && andSearchQuery.equals("") ? " " : " and ") + originTarget.get(target[i]) + " like '%" + keyword[i] + "%' ";
						}
					}
				}
			}

			String totalOrSearchQuery = orSearchQuery.trim().equals("") ? "" : " ( " + orSearchQuery + " ) ";

			totalSearchQuery = orSearchQuery == "" && andSearchQuery == "" ? "" : " where " + totalOrSearchQuery + andSearchQuery + nameQuery;
		}

		String queryn1 = "select * " + " from (select * from (" + " select * from er_event" + " where" + " service_id not in (" + " (select service_id from er_event where service_type = '112A' and event_status = 4)" + " ) and" + " service_id not in (" + " (select service_id from er_event where service_type = '112B' and event_status = 2)" + " ) and" + " service_id not in (" + " (select service_id from er_event where service_type = 'DSC' and event_status = 2)" + " ) and" + " service_id not in ("
				+ " (select service_id from er_event where service_type = 'DUC' and event_status = 2)" + " ) and" + " service_id not in (" + " (select service_id from er_event where service_type = '119F' and event_status = 2)" + " ) " + " order by inserted desc" + " limit 18446744073709551615" + " ) as t" + " group by service_id) as tt" + totalSearchQuery;

		Query query1 = session.createNativeQuery(queryn1);

		LOG.info("query1 : " + queryn1);

		String queryn2 = "select count(tt.seq) " + " from (select * from (" + " select * from er_event" + " where" + " service_id not in (" + " (select service_id from er_event where service_type = '112A' and event_status = 4)" + " ) and" + " service_id not in (" + " (select service_id from er_event where service_type = '112B' and event_status = 2)" + " ) and" + " service_id not in (" + " (select service_id from er_event where service_type = 'DSC' and event_status = 2)" + " ) and" + " service_id not in ("
				+ " (select service_id from er_event where service_type = 'DUC' and event_status = 2)" + " ) and" + " service_id not in (" + " (select service_id from er_event where service_type = '119F' and event_status = 2)" + " ) " + " order by inserted desc" + " limit 18446744073709551615" + " ) as t" + " group by service_id) as tt" + totalSearchQuery;
		Query query2 = session.createNativeQuery(queryn2);

		LOG.info("query2 : " + queryn2);

		if (searchParam != null && searchParam.getPage() != null) {

			rd.setTotal(((BigInteger) query2.getSingleResult()).longValue());

			int offset = (Integer.parseInt(searchParam.getPage()) - 1) * Integer.parseInt(searchParam.getLimit());

			query1.setFirstResult(offset).setMaxResults(Integer.parseInt(searchParam.getLimit()));

		} else {
			query1.setFirstResult(0);
		}

		List<Object[]> temp = query1.getResultList();

		for (Object[] item : temp) {
			ErEvent event = new ErEvent();
			event.setSeq(item[0] == null ? null : ((BigInteger) item[0]).longValue());
			event.setEventStatus(item[1] == null ? null : (Integer) item[1]);
			event.setEventType(item[2] == null ? null : (Integer) item[2]);
			event.setEventYmdhms(item[3] == null ? null : (String) item[3]);
			event.setInserted(item[4] == null ? null : (Timestamp) item[4]);
			event.setInsertedId(item[5] == null ? null : ((BigInteger) item[5]).longValue());
			event.setInsertedIp(item[6] == null ? null : (String) item[6]);
			event.setNote(item[7] == null ? null : (String) item[7]);
			event.setServiceId(item[8] == null ? null : ((BigInteger) item[8]).longValue());
			event.setServiceType(item[9] == null ? null : (String) item[9]);
			event.setUpdated(item[10] == null ? null : (Timestamp) item[10]);
			event.setUpdatedId(item[11] == null ? null : ((BigInteger) item[11]).longValue());
			event.setUpdatedIp(item[12] == null ? null : (String) item[12]);
			event.setUseClass(item[13] == null ? null : (Integer) item[13]);
			event.setUserIp(item[14] == null ? null : (String) item[14]);
			event.setUserId(item[16] == null ? null : (String) item[16]);
			event.setOcNo(item[17] == null ? null : (String) item[17]);
			// 상황전파
			event.setSpreadContent(item[18] == null ? null : (String) item[18]);
			event.setSpreadId(item[19] == null ? null : (String) item[19]);
			event.setSpreadInserted(item[20] == null ? null : (Timestamp) item[20]);
			event.setSpreadWhether(item[21] == null ? null : (Integer) item[21]);
			event.setSpreadTel(item[22] == null ? null : (String) String.valueOf(item[22]));

			eventList.add(event);
		}

		ModelMapper mapper = ModelMapperUtils.getModelMapper();

		if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}

		for (int i = 0; i < eventList.size(); i++) {

			if (nonNull(eventList.get(i))) {

				dest = convert(eventList.get(i));

				if (dest.getServiceId() != null && dest.getServiceType() != null) {
					String sType = dest.getServiceType();
					Long sSeq = dest.getServiceId();
					switch (sType) {
					case "119F":
						Er119Repository er119 = RepositoryInterceptor.generateRepository(Er119Repository.class);
						dest.setContent(er119.findOneByErId(sSeq));
						break;
					case "112A":
						Es112MtmdaReceptRepository er112a = RepositoryInterceptor.generateRepository(Es112MtmdaReceptRepository.class);
						dest.setContent(er112a.getOneByReceptId(sSeq));
						break;
					case "112B":
						Er112vRepository er112b = RepositoryInterceptor.generateRepository(Er112vRepository.class);
						dest.setContent(er112b.findOneByErId(sSeq));
						break;
					case "DSC":
						MgRepository dsc = RepositoryInterceptor.generateRepository(MgRepository.class);
						dest.setContent(dsc.findOneByMgId(sSeq));
						break;
					}
				}
			}

			Map map = Util.convertObjectToMap(dest);
			json.add(map);

		}

		rd.setData(json);

		return rd;

	}

	default ErEventDto convert(ErEvent find) {
		ErEvent temp = find;

		Type type = new TypeToken<ErEventDto<?>>() {
		}.getType();

		ModelMapper mapper = ModelMapperUtils.getModelMapper();

		if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}

		ErEventDto<?> destination = mapper.map(temp, type);

		return destination;
	}

}
