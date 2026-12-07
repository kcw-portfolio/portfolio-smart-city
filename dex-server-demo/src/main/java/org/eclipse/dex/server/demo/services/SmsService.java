package org.eclipse.dex.server.demo.services;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.Sms;
import org.eclipse.dex.server.demo.db.models.Sms.AvailableResponse;
import org.eclipse.dex.server.demo.db.models.Sms.SmsRequest;
import org.eclipse.dex.server.demo.db.models.Sms.SmsResponse;
import org.eclipse.dex.server.demo.db.models.SmsForm;
import org.eclipse.dex.server.demo.db.models.SmsForm.SmsFormRequest;
import org.eclipse.dex.server.demo.db.models.SmsForm.SmsFormResponse;
import org.eclipse.dex.server.demo.db.models.SmsTemplate;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.SmsFormRepository;
import org.eclipse.dex.server.demo.repositories.SmsRepository;
import org.eclipse.dex.server.demo.repositories.SmsTemplateRepository;
import org.eclipse.dex.server.demo.repositories.UserRepository;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class SmsService {

	private static final Logger LOG = LoggerFactory.getLogger(SmsService.class);

	private UserRepository repository;

	private SmsRepository smsRepository;

	private SmsFormRepository smsFormRepository;

	private SmsTemplateRepository smsTemplateRepository;
	
	private ErEventService erEventService = new ErEventService();

	public SmsService() {
		this.repository = RepositoryInterceptor.generateRepository(UserRepository.class);
		this.smsRepository = RepositoryInterceptor.generateRepository(SmsRepository.class);
		this.smsFormRepository = RepositoryInterceptor.generateRepository(SmsFormRepository.class);
		this.smsTemplateRepository = RepositoryInterceptor.generateRepository(SmsTemplateRepository.class);
	}

	public SmsResponse sendSms(Long seq, SmsRequest smsRequest, Integer mode) {
		return sendSms(seq, smsRequest, null, null, mode);
	}

	public SmsResponse sendTemplate(Long seq, SmsRequest smsRequest, Map<String, String> map, Integer mode) {
		return sendSms(seq, smsRequest, map, null, mode);
	}

	public SmsResponse sendForm(Long seq, Long form, Integer mode) {
		return sendSms(seq, null, null, form, mode);
	}

	public SmsResponse sendSms(Long seq, SmsRequest smsRequest, Map<String, String> tmap, Long form, Integer mode) {

		SmsResponse result = new SmsResponse();

		Integer[] resultArr = new Integer[2];
		resultArr[0] = 0;
		resultArr[1] = 0;

		String msgId = "";

		String num = null;

		SmsForm smsForm = null;

		try {

			// 100건씩 잘라 보내기
			// 바로 문자 전송 처리
			if (nonNull(form)) {
				smsForm = getSmsFormSeq(form);
				num = smsForm.getReceivers();
			} else {
//				num = Arrays.toString(smsRequest.getTo()).substring(1,
//						Arrays.toString(smsRequest.getTo()).length() - 1);
				
//				num = smsRequest.getTo();
				
				//DB에서 정보 뽑아서 to컬럼과 합치기

				List<String> telArray = new ArrayList<>();

				if(nonNull(smsRequest.getUser())) {
					String[] userArray = smsRequest.getUser().split(",");
					for(String id: userArray) {
						if(id != null && !"".equals(id.trim())) {
							User user = repository.findOneById(id);
							String phoneNum = null;
							if(user != null) {
								phoneNum = repository.findOneById(id).getPhone();
							}
							if(phoneNum != null) {
								telArray.add(phoneNum);
							}
						}
					}
				}
				
				String telArrayToString = telArray.stream().map(x-> String.valueOf(x)).collect(Collectors.joining(","));
				String toValue = smsRequest.getTo();
				String totalNum = isNull(toValue) || toValue.equals("") ? telArrayToString : toValue +","+telArrayToString;  
				num = totalNum;
			}

			String preUser = "," + (nonNull(num) ? num : "");
			String[] userCount = preUser.split(",");
			String users = "";
			Integer size = userCount.length;
			Integer[] middleArr;

			// Integer digit = 0;

			for (int i = 0; i < size; i++) {
				if (i != 0)
					users += userCount[i].trim() + ",";
				if (i != 0 && (i % 100) == 0) {
					if (users.lastIndexOf(",") > 0) {
						users = users.substring(0, users.length() - 1);
					}
					Map<String, String> map = setParams(seq, tmap, smsRequest, smsForm, users);
					if (mode != 0) {
						middleArr = resultCount(map, connect(map));
						// 정상 모드 아니면 (테스트, 실제 모드)
						resultArr[0] += middleArr[0];
						resultArr[1] += middleArr[1];
						msgId = msgId + "," + middleArr[2];
					} else {
						LOG.info("sms test mode");
					}
					users = "";
				}
			}

			// 바로 나머지 문자 전송
			if (users.length() > 0) {
				Map<String, String> map;
				if (users.lastIndexOf(",") > 0) {
					users = users.substring(0, users.length() - 1);
				}
				if (nonNull(form)) {
					map = setParams(null, null, null, smsForm, users);
				} else {
					map = setParams(seq, tmap, smsRequest, null, users);
				}

				if (mode != 0) {
					String cResult = connect(map);
					middleArr = resultCount(map, cResult);
					// 정상 모드 아니면 (테스트, 실제 모드)
					resultArr[0] += middleArr[0];
					resultArr[1] += middleArr[1];
					result.setSuccess(resultArr[0]);
					result.setFail(resultArr[1]);
					msgId = msgId + "," + middleArr[2];
					insertRecord(map, resultArr, msgId.substring(1));
					if (nonNull(form)) {
						deleteRecord(form);
					}
					
					//상황전파
				if(nonNull(smsRequest.getType())) {
					switch(smsRequest.getType()) {
					case "event-propagate" : 
						if(nonNull(smsRequest.getDataset().getSeq())) {
							ErEvent erEvent = new ErEvent();
							erEvent.setSpreadInserted(new Date());
							erEvent.setSpreadWhether(1);
							erEvent.setSpreadContent(smsRequest.getBody());
							erEvent.setSpreadId(smsRequest.getUser());
							erEvent.setSpreadTel(smsRequest.getTo());
							erEventService.updateOne(smsRequest.getDataset().getSeq(), erEvent);
						}
						
					}
					
				}
				} else {
					LOG.info("sms test mode");
					result.setSuccess(null);
					result.setFail(null);
				}
			}
		} catch (Exception e) {
			LOG.warn(e.getMessage());
			LOG.info("sms exception error");
			e.printStackTrace();
			result.setSuccess(null);
			result.setFail(null);
		}
		return result;
	}

	private Integer[] resultCount(Map<String, String> map, String result) {

		Integer[] resultArr = new Integer[3];

		resultArr[0] = 0;
		resultArr[1] = 0;
		resultArr[2] = null;

		JSONObject jobject = null;

		String resultCode;

		if (nonNull(result)) {
			JSONParser parser = new JSONParser();
			Object obj = null;
			try {
				obj = parser.parse(result);
			} catch (ParseException e) {
				e.printStackTrace();
			}
			jobject = (JSONObject) obj;
		}

		if (nonNull(jobject)) {
			resultCode = jobject.get("result_code").toString();
			if (Integer.parseInt(resultCode) < 0)
				resultArr[1] += map.get("receivers").split(",").length;
			else {
				resultArr[0] += Integer.parseInt(jobject.get("success_cnt").toString());
				resultArr[1] += Integer.parseInt(jobject.get("error_cnt").toString());
				resultArr[2] = Integer.parseInt(jobject.get("msg_id").toString());
			}
		}

		return resultArr;
	}

	private Map<String, String> setParams(Long seq, Map<String, String> map, SmsRequest smsRequest, SmsForm smsForm,
			String receivers) {
		try {
			// 메세지 전송 데이터 Parameter 셋팅
			// Start--------------------------------------------------
			// 문자 기본 정보 가져오기
			// 기본정보

			Map<String, String> getParams = new HashMap<>();

			String sender = AppConfig.getProperties().getProperty("smsSender").trim();
			String url = AppConfig.getProperties().getProperty("smsUrl1").trim();
			String key = AppConfig.getProperties().getProperty("smsKey").trim();
			String user_id = AppConfig.getProperties().getProperty("smsUserId").trim();

			if (nonNull(smsForm)) {
				getParams.put("title", smsForm.getSubject());
				getParams.put("msg", smsForm.getBody());
				getParams.put("testmode_yn", "N");
			} else {
				if (nonNull(smsRequest.getDestination()) && smsRequest.getDestination().length() != 0)
					getParams.put("destination", smsRequest.getDestination());
				getParams.put("msg_type", smsRequest.getMsg_type());
				if (nonNull(smsRequest.getTemplate())) {
					SmsTemplate smsTemplate = getTemplateSeqById(smsRequest.getTemplate());
					if (nonNull(smsTemplate)) {
						String content = smsTemplate.getBody();
						if (nonNull(map)) {
							for (Entry<String, String> ele : map.entrySet()) {
								String filter = "{{" + ele.getKey() + "}}";
								String changer = nonNull(ele.getValue()) ? ele.getValue() : " ";
								content = content.replace(filter, changer);
							}
						}
						getParams.put("title", smsTemplate.getSubject());
						getParams.put("msg", content);
					}
				} else {
					getParams.put("title", smsRequest.getSubject());
					getParams.put("msg", smsRequest.getBody());
				}
				getParams.put("rdate", smsRequest.getRdate());
				getParams.put("rtime", smsRequest.getRtime());

				if (smsRequest.getTestmode_yn() == null) {
					smsRequest.setTestmode_yn("N"); // 테스트 전송 아님으로 처리
				}
				getParams.put("testmode_yn", smsRequest.getTestmode_yn());
			}
			getParams.put("sender_id", String.valueOf(seq));
			getParams.put("receiver", receivers);
			getParams.put("url", url);
			getParams.put("key", key);
			getParams.put("user_id", user_id);
			getParams.put("sender", sender);

			// 메세지 전송 데이터 Parameter 셋팅 End--------------------------------------------------
			return getParams;
		} catch (Exception e) {
			LOG.info(e.getMessage());
			return null;
		}
	}

	private String connect(Map<String, String> map) throws IOException {
		String result = null;

		try {
			// 메세지 전송 Start--------------------------------------------------

			URL url = new URL(map.get("url"));
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
			conn.setDoOutput(true);
			LOG.debug("getQuery : " + map);
			OutputStream os = conn.getOutputStream();
			BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
			writer.write(getQuery(map));
			writer.flush();
			writer.close();
			os.close();

			BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "euc-kr"));

			String inputLine;
			while ((inputLine = in.readLine()) != null) { // response 출력
				result = inputLine;
				LOG.debug(inputLine);
			}

			in.close();
			// 메세지 전송 End--------------------------------------------------

		} catch (RuntimeException | MalformedURLException e) {
			e.printStackTrace();
		}
		return result;
	}

	public String getQuery(Map<String, String> params) throws UnsupportedEncodingException {
		StringBuilder result = new StringBuilder();
		boolean first = true;

		for (Map.Entry<String, String> entry : params.entrySet()) {
			if (nonNull(entry.getValue())) {
				if (first)
					first = false;
				else
					result.append("&");

				result.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
				result.append("=");
				result.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
			}
		}

		LOG.debug("key value : " + result.toString());

		return result.toString();
	}

	private void insertRecord(Map<String, String> map, Integer[] arr, String msgId) {

		Date current = new Date();

		String body = map.get("message");
		// messageId = Long.parseLong(jobject.get("msg_id").toString());
		Integer successCount = arr[0];
		Integer failureCount = arr[1];

		Sms smsRecord = new Sms(map.get("sender_id"), msgId, map.get("receiver"), map.get("title"), map.get("msg"),
				successCount, failureCount, current);

		insertHistory(smsRecord);
	}

	private void deleteRecord(Long seq) {
		if (nonNull(seq)) {
			String[] arr = new String[1];
			arr[0] = seq.toString();
			deleteForm(arr);
		}
	}

	public SmsTemplate findTemplateOneBySeq(Long seq) {

		return smsTemplateRepository.findOneBySeq(seq);
	}

	public ResultDataTable findSmsAll(SearchParam searchParam) {

		ResultDataTable result = smsRepository.findAll(searchParam);

		if (result == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		List<Sms> origin = (List<Sms>) result.getData();
		SmsRequest change;
		List<SmsRequest> changeList = new ArrayList<>();

		for (int i = 0; i < origin.size(); i++) {
			change = new SmsRequest();
			change.setSeq(origin.get(i).getSeq());
			change.setSenderId(origin.get(i).getSenderId());
			change.setResultId(origin.get(i).getResultId());
			change.setTo(origin.get(i).getReceivers().split(","));
			change.setSubject(origin.get(i).getSubject());
			change.setBody(origin.get(i).getBody());
			change.setSuccess(origin.get(i).getSuccess());
			change.setFail(origin.get(i).getFail());
			change.setInserted(origin.get(i).getInserted());
			change.setUpdated(origin.get(i).getUpdated());

			changeList.add(change);

		}

		result.setData(changeList);

		return result;
	}

	public ResultDataTable findSmsTemplateAll(SearchParam searchParam) {

		return smsTemplateRepository.findAll(searchParam);
	}

	public ResultDataTable findSmsFormAll(SearchParam searchParam) {

		ResultDataTable smsForm = smsFormRepository.findAll(searchParam);
		List<SmsForm> temp = (List<SmsForm>) smsForm.getData();
		List<SmsFormRequest> result = new ArrayList<>();
		for(int i = 0; i < temp.size(); i++) {
			if(nonNull(temp.get(i))) {
				String[] to = nonNull(temp.get(i).getReceivers()) ? temp.get(i).getReceivers().split(",") : null;
				String[] user = nonNull(temp.get(i).getUser()) ? temp.get(i).getUser().split(",") : null;
				SmsFormRequest change = new SmsFormRequest(temp.get(i).getSeq(), to, temp.get(i).getSubject(), temp.get(i).getBody(), user, temp.get(i).getInserted(), temp.get(i).getUpdated());
				result.add(change);
			}
 		}
		smsForm.setData(result);
				
		return smsForm;
	}

	public Sms getSmsSeq(Long seq) {

		return smsRepository.findOneBySeq(seq);
	}

	private SmsForm getSmsFormSeq(Long seq) {
		return smsFormRepository.findOneBySeq(seq);
	}

	public SmsTemplate getTemplateSeqById(String id) {

		return smsTemplateRepository.getOneById(id);
	}

	public Sms insertHistory(Sms sms) {

		if (sms == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		return smsRepository.insert(sms);
	}

	public SmsTemplate insertTemplate(SmsTemplate smsTemplate) {

		if (smsTemplate == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		return smsTemplateRepository.insert(smsTemplate);
	}

	public SmsFormResponse insertForm(SmsForm smsForm) {

		if (smsForm == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		smsForm = smsFormRepository.insert(smsForm);

		SmsFormResponse smsFormResponse = new SmsFormResponse(smsForm.getSeq(),
				isNull(smsForm.getReceivers()) ? null : smsForm.getReceivers().split(","), smsForm.getSubject(),
				smsForm.getBody(), smsForm.getInserted(), smsForm.getUpdated());

		return smsFormResponse;
	}

	public SmsFormRequest updateSmsForm(Long seq, SmsFormRequest smsFormRequest) throws Exception {

		SmsFormRequest rtnSms = null;
		ObjectMapper mapper = new ObjectMapper();
		SmsForm oriSms = null;
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		SmsForm smsForm = new SmsForm();
		smsForm.setBody(smsFormRequest.getBody());
		smsForm.setInserted(smsFormRequest.getInserted());
		smsForm.setNote(smsFormRequest.getNote());
//		smsForm.setReceivers(isNull(smsFormRequest.getTo()) ? null : Arrays.toString(smsFormRequest.getTo()).substring(1,
//				Arrays.toString(smsFormRequest.getTo()).length() - 1));
		smsForm.setReceivers(isNull(smsFormRequest.getTo()) ? null : smsFormRequest.getTo());
		smsForm.setSubject(smsFormRequest.getSubject());
//		smsForm.setToken(smsFormRequest.getToken());
		smsForm.setUseClass(smsFormRequest.getUseClass());
		oriSms = getSmsFormSeq(seq);
		SmsForm finalSms = null;
		smsForm.setUpdated(new Date());
		String updateJsonString = mapper.writeValueAsString(smsForm);
		LOG.debug("updateJsonString : " + updateJsonString);
		// null 아닌 데이터 원시데이터에서 가져와 셋팅
		finalSms = mapper.readerForUpdating(oriSms).readValue(updateJsonString);
		smsFormRepository.update(finalSms);
		smsForm = getSmsFormSeq(seq);
		smsFormRequest.setSeq(smsForm.getSeq());
		smsFormRequest.setBody(smsForm.getBody());
		smsFormRequest.setInserted(smsForm.getInserted());
		smsFormRequest.setNote(smsForm.getNote());
		smsFormRequest.setTo(smsForm.getReceivers().split(","));
		smsFormRequest.setSubject(smsForm.getSubject());
//		smsFormRequest.setToken(smsForm.getToken());
		smsFormRequest.setUpdated(smsForm.getUpdated());
		smsFormRequest.setUseClass(smsForm.getUseClass());
		rtnSms = smsFormRequest;

		return rtnSms;
	}

	public SmsTemplate updateTemplate(Long seq, SmsTemplate smsTemplate) {
		SmsTemplate rtnSms = null;
		ObjectMapper mapper = new ObjectMapper();
		SmsTemplate oriSms = null;
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

		try {
			oriSms = findTemplateOneBySeq(seq);
			SmsTemplate finalSms = null;
			smsTemplate.setUpdated(new Date());
			String updateJsonString = null;
			updateJsonString = mapper.writeValueAsString(smsTemplate);

			LOG.debug("updateJsonString : " + updateJsonString);
			// null 아닌 데이터 원시데이터에서 가져와 셋팅
			finalSms = mapper.readerForUpdating(oriSms).readValue(updateJsonString);

			smsTemplateRepository.update(finalSms);
			rtnSms = findTemplateOneBySeq(seq);

		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return rtnSms;
	}

	public void deleteSms(String[] seqList) {

		try {

			for (String userSeq : seqList) {

//				Sms delSms = getSmsSeq(Long.parseLong(userSeq));
				smsRepository.deleteBySeq(Long.parseLong(userSeq));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void deleteTemplate(String[] seqList) {

		try {

			for (String templateSeq : seqList) {

//				SmsTemplate delTemplate = findTemplateOneBySeq(Long.parseLong(templateSeq));
				smsTemplateRepository.deleteBySeq(Long.parseLong(templateSeq));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void deleteForm(String[] seqList) {

		try {

			for (String formSeq : seqList) {

//				SmsForm delForm = getSmsFormSeq(Long.parseLong(formSeq));
				smsFormRepository.deleteBySeq(Long.parseLong(formSeq));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public List<SmsTemplate> updateMultipleTemplate(List<SmsTemplate> smsTemplate) {

		List<SmsTemplate> rtnSms = new ArrayList<>();

		for (int i = 0; i < smsTemplate.size(); i++) {
			rtnSms.add(updateTemplate(smsTemplate.get(i).getSeq(), smsTemplate.get(i)));
		}

		return rtnSms;
	}

	public Long getUserCount(String id) {
		return repository.countById(id);
	}

	public User findOneBySeq(Long seq) {
		return repository.findOneBySeq(seq);
	}

	public List<User> findAllBySeqList(String[] seqList) {
		List<Long> search = Arrays.asList(seqList).stream().map(Long::parseLong).collect(Collectors.toList());
		ResultDataTable result = repository.findAllBySeqIn(search);
		return (List<User>) result.data;
	}

	public SmsFormResponse insertForm(HttpServletRequest req, SmsFormRequest smsFormRequest) throws Exception {
		SmsFormResponse inserted = null;

		SmsForm smsForm = new SmsForm();

		smsForm.setBody(smsFormRequest.getBody());
		smsForm.setInserted(new Date());
		smsForm.setNote(smsFormRequest.getNote());
//		smsForm.setReceivers(isNull(smsFormRequest.getTo()) ? null : Arrays.toString(smsFormRequest.getTo()).substring(1,
//				Arrays.toString(smsFormRequest.getTo()).length() - 1));
		
//		//DB에서 정보 뽑아서 to컬럼과 합치기
//		String[] userArray = smsFormRequest.getUser().split(",");
//		List<String> telArray = new ArrayList<>();
//
//		for(String id: userArray) {
//			if(id != null && !"".equals(id.trim())) {
//				User user = repository.findOneById(id);
//				String phoneNum = null;
//				if(user != null) {
//					phoneNum = repository.findOneById(id).getPhone();
//				}
//				if(phoneNum != null) {
//					telArray.add(phoneNum);
//				}
//			}
//		}
//		
//		String telArrayToString = telArray.stream().map(x-> String.valueOf(x)).collect(Collectors.joining(","));
//		String toValue = smsFormRequest.getTo();
//		String totalNum = isNull(toValue) || toValue.equals("") ? telArrayToString : toValue +","+telArrayToString;  
//		smsForm.setReceivers(isNull(totalNum) ? null : totalNum.trim());
		smsForm.setUser(smsFormRequest.getUser());
		smsForm.setReceivers(smsFormRequest.getTo());
		smsForm.setSubject(smsFormRequest.getSubject());

		User loginInfo = null;
		HttpSession session = req.getSession(true);
//		String token = null;

//		Object tokenData = null;

		if (nonNull(session) && nonNull(session.getAttribute("LOGIN"))) {
			loginInfo = (User) session.getAttribute("LOGIN");
		}

		/* if (nonNull(tokenData)) {
			token = (String) tokenData;
		}

		if (isNull(loginInfo) && isNull(token)) {
			token = generateToken();
			smsForm.setToken(token);
			session.setAttribute("TOKEN", token);
			session.setMaxInactiveInterval(Integer.parseInt(AppConfig.getProperties().getProperty("sessionTimeout")));

		} else {
			if (isNull(loginInfo)) {
				smsForm.setToken(token);
			} else if (isNull(token)) {
				smsForm.setToken((loginInfo.getSeq()).toString());
			} else {
				session.removeAttribute("TOKEN");
				smsForm.setToken((loginInfo.getSeq()).toString());
			}
		} */

		inserted = insertForm(smsForm);

		return inserted;
	}

	public SmsFormRequest updateForm(HttpServletRequest req, Long seq, SmsFormRequest smsFormRequest) throws Exception {

		User loginInfo = null;
		HttpSession session = req.getSession(true);
//		String token = null;

//		Object tokenData = null;

		if (nonNull(session) && nonNull(session.getAttribute("LOGIN"))) {
			loginInfo = (User) session.getAttribute("LOGIN");
		}

/*		if (nonNull(session) && nonNull(session.getAttribute("TOKEN"))) {
			tokenData = session.getAttribute("TOKEN");
		}

		if (nonNull(tokenData)) {
			token = (String) tokenData;
		}

		if (isNull(loginInfo) && isNull(token)) {
			token = generateToken();
			smsFormRequest.setToken(token);
			session.setAttribute("TOKEN", token);
			session.setMaxInactiveInterval(Integer.parseInt(AppConfig.getProperties().getProperty("sessionTimeout")));

		} else {
			if (isNull(loginInfo)) {
				smsFormRequest.setToken(token);
			} else if (isNull(token)) {
				smsFormRequest.setToken(loginInfo.getSeq().toString());
			} else {
				session.removeAttribute("TOKEN");
				smsFormRequest.setToken(loginInfo.getSeq().toString());
			}
		} */

		return updateSmsForm(seq, smsFormRequest);

	}

	public AvailableResponse smsAvailable() throws IOException {

		AvailableResponse result = new AvailableResponse();

		String str = "";

		Map<String, String> getParams = new HashMap<>();

		try {
			String url2 = AppConfig.getProperties().getProperty("smsUrl2");
			String key = AppConfig.getProperties().getProperty("smsKey");
			String userId = AppConfig.getProperties().getProperty("smsUserId");

			URL url = new URL(url2);
			getParams.put("key", key);
			getParams.put("user_id", userId);
			// 메세지 전송 Start--------------------------------------------------
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
			conn.setDoOutput(true);
			OutputStream os = conn.getOutputStream();
			BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
			writer.write(getQuery(getParams));
			writer.flush();
			writer.close();
			os.close();
			BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "euc-kr"));

			String inputLine;
			while ((inputLine = in.readLine()) != null) { // response 출력
				str = inputLine;
				LOG.debug(inputLine);
			}

			in.close();
			// 메세지 전송 End--------------------------------------------------

			JSONObject jobject = null;

			if (nonNull(str)) {
				JSONParser parser = new JSONParser();
				Object obj = parser.parse(str);
				jobject = (JSONObject) obj;
			}

			if (nonNull(jobject)) {
				String resultCode = jobject.get("result_code").toString();
				if (nonNull(resultCode) && Integer.parseInt(resultCode) > 0) {
					result.setSms(Integer.parseInt(jobject.get("SMS_CNT").toString()));
					result.setMms(Integer.parseInt(jobject.get("MMS_CNT").toString()));
				}
			}

		} catch (RuntimeException | ParseException e) {
			e.printStackTrace();
			return result;
		}
		return result;
	}

/*	private String generateToken() {
		MessageDigest md;

		try {
			md = MessageDigest.getInstance("MD5");
		} catch (NoSuchAlgorithmException e) {
			LOG.error("code error ", e);
			throw new RuntimeException(e);
		}

		StringBuffer hexString = new StringBuffer();
		byte[] data = md.digest(RandomStringUtils.randomAlphabetic(10).getBytes());
		for (int i = 0; i < data.length; i++) {
			hexString.append(Integer.toHexString((data[i] >> 4) & 0x0F));
			hexString.append(Integer.toHexString(data[i] & 0x0F));
		}
		return hexString.toString();

	} */

}
