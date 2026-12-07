package org.eclipse.dex.server.demo.smartcity.base.services;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.dto.Es112MtmdaReceptVo;
import org.eclipse.dex.server.demo.smartcity.base.dto.Es112MtmdaReceptVo.Es112MtmdaReceptAtchDto;
import org.eclipse.dex.server.demo.smartcity.base.dto.Es112MtmdaReceptVo.Es112MtmdaReceptDto;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetFileId;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetFileId.SetFileIdDto;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetReceptPrcsOk;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetReceptPrcsOk.SetReceptPrcsOkDto;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetRecvNo;
import org.eclipse.dex.server.demo.smartcity.base.dto.SetRecvNo.SetRecvNoDto;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent.ErEventDto;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaRecept;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtch;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Es112MtmdaReceptAtchRepository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Es112MtmdaReceptRepository;
import org.eclipse.dex.server.demo.smartcity.module.util.Util;
import org.eclipse.dex.server.demo.smartcity.module.ws.WebSocket;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.MappingUtils;
import org.eclipse.dex.server.demo.utils.ModelMapperUtils;
import org.eclipse.dex.server.demo.utils.NetWorkUtils;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Es112MtmdaReceptService {

	private static final Logger LOG = LoggerFactory.getLogger(Es112MtmdaReceptService.class);

	private Es112MtmdaReceptRepository es112MtmdaReceptRepository;
	private Es112MtmdaReceptAtchRepository es112MtmdaReceptAtchRepository;

	private ErEventService erEventService = new ErEventService();

	ModelMapper mapper = new ModelMapper();

	public Es112MtmdaReceptService() {
		this.es112MtmdaReceptRepository = RepositoryInterceptor.generateRepository(Es112MtmdaReceptRepository.class);
		this.es112MtmdaReceptAtchRepository = RepositoryInterceptor.generateRepository(Es112MtmdaReceptAtchRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return es112MtmdaReceptRepository.findAll(searchParam);
	}

	public Es112MtmdaReceptVo findAllCasual(SearchParam searchParam) {

		Es112MtmdaReceptVo resultData = new Es112MtmdaReceptVo();

		Date current = new Date();

		SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
		String date = format.format(current);

		try {
			//수집 콜백 시 파일 처리일자 없고 수집완료 여부 N 인것 불러와야함
			List<Es112MtmdaRecept> list = (List<Es112MtmdaRecept>) es112MtmdaReceptRepository.findByReceptPrcsYnAndFileIdReturnYmdHmsIsNotNull('N').getData();
//			List<Es112MtmdaRecept> list = (List<Es112MtmdaRecept>) es112MtmdaReceptRepository.findByReceptPrcsYn('N').getData();

			
			List<Es112MtmdaReceptAtchDto> imgList = new ArrayList<>();
			List<Es112MtmdaReceptDto> dataList = new ArrayList<>();
			//test 
			String fileId = "";

			if (nonNull(list) && !list.isEmpty()) {
				int size = list.size();
				int imgListSize = 0;
				//수집요청 회신시 응답일시 플랫폼 시간 추가 
				resultData.setRetYmdHms(dateCustom(new Date(), 1));
				resultData.setRetCnt(size);

				for (int i = 0; i < size; i++) {
					Es112MtmdaReceptAtchDto atchDto = new Es112MtmdaReceptAtchDto();
					imgListSize = (list.get(i).getImageSet().isEmpty() || list.get(i).getImageSet() == null) ? 0 : list.get(i).getImageSet().size();

					for (int j = 0; j < imgListSize; j++) {
						fileId = list.get(i).getImageSet().get(j).getFileId();
						atchDto = new Es112MtmdaReceptAtchDto(list.get(i).getImageSet().get(j).getFileId(), list.get(i).getImageSet().get(j).getImgTyCd());
						//						LOG.info("atchDto : " + atchDto.toString());
						imgList.add(atchDto);
					}
					//					LOG.info("LOGEnter1");
					Es112MtmdaReceptDto dto = new Es112MtmdaReceptDto(/*null 응답처리일시,*/ list.get(i).getReceptYmd(), list.get(i).getEvtOcrNo(), 
							list.get(i).getMtmdaPrcsState(), list.get(i).getTitle(), list.get(i).getImgStartYmdHms(), list.get(i).getImgEndYmdHms(), list.get(i).getPointX(),
							list.get(i).getPointY(), list.get(i).getAdresNm(), list.get(i).getConts(), list.get(i).getReceptNm(), list.get(i).getReceptTelno(), imgListSize, imgList/*, fileId*/);
					//					LOG.info("dto : " + dto.toString());
					dataList.add(dto);
				}

				// update
				for (int j = 0; j < size; j++) {
					//                    list.get(j).setRecept_prcs_yn('Y');
					list.get(j).setReceptPrcsYmdHms(date);
					//기록을 위해 테이블에 응답일시 컬럼 추가하여 해당 컬럼에 값 추가 (1)
					list.get(j).setRetYmdHms1(format.format(resultData.getRetYmdHms()));
					es112MtmdaReceptRepository.update(list.get(j));
				}

				//				LOG.info("dataList : " + dataList.toString());
				resultData.setRetData(dataList);

			}
		} catch (Exception e) {
			//예외처리
			LOG.error(e.getMessage());
		}
		return resultData;
	}

	public Es112MtmdaRecept findOneByMgId(Long seq) {
		return es112MtmdaReceptRepository.findOneByMgId(seq);
	}

	public Es112MtmdaRecept getOneByEventNo(String creNo) {
		// TODO Auto-generated method stub
		return es112MtmdaReceptRepository.getOneByEvtOcrNo(creNo);
	}

	public void update(Es112MtmdaRecept es112MtmdaRecept) {
		es112MtmdaReceptRepository.update(es112MtmdaRecept);
	}

	public Es112MtmdaRecept getOneByReceptId(Long receptId) {
		// TODO Auto-generated method stub
		return es112MtmdaReceptRepository.getOneByReceptId(receptId);
	}

	public Es112MtmdaRecept insert(Es112MtmdaRecept es112MtmdaRecept, HttpServletRequest req) {
		Date current = new Date();
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		// TODO Auto-generated method stub
		es112MtmdaRecept.setInsertedId(LoginInfo.getLoginInfo(req).getUserSeq());
		es112MtmdaRecept.setInsertedIp(NetWorkUtils.getClientIp(req));
		// 처리상태 03 넣기 
		es112MtmdaRecept.setMtmdaPrcsState("02");
		//접수유형 20 넣기
		es112MtmdaRecept.setMtmdaPrcsTyCd("20");
		//수집완료 여부 'n' 넣기
		es112MtmdaRecept.setReceptPrcsYn('N');
		//접수일자 넣기
		es112MtmdaRecept.setReceptYmd(format.format(current));
		return es112MtmdaReceptRepository.insert(es112MtmdaRecept);
	}

	public Es112MtmdaRecept updateOne(Long seq, Es112MtmdaRecept es112MtmdaRecept) {
		Es112MtmdaRecept rtnOne = null;
		ObjectMapper mapper = new ObjectMapper();
		Es112MtmdaRecept oriOne = null;
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

		try {
			oriOne = getOneByReceptId(seq);
			Es112MtmdaRecept finalMapper = null;
			es112MtmdaRecept.setUpdated(new Date());
			String updateJsonString = null;
			updateJsonString = mapper.writeValueAsString(es112MtmdaRecept);

			LOG.debug("updateJsonString : " + updateJsonString);
			//null 아닌 데이터 원시데이터에서 가져와 셋팅
			finalMapper = mapper.readerForUpdating(oriOne).readValue(updateJsonString);
			
			es112MtmdaReceptRepository.update(finalMapper);
			rtnOne = getOneByReceptId(seq);

		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return rtnOne;
	}

	public void delete(String[] seqList) {
		try {

			for (String seq : seqList) {

				es112MtmdaReceptRepository.deleteBySeq(Long.parseLong(seq));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public Boolean insertEvent(Es112MtmdaRecept es112MtmdaRecept, HttpServletRequest req, boolean flag) {

		HttpSession httpSession = req.getSession(false);
		User loginUser = null;

		if (httpSession != null && httpSession.getAttribute("LOGIN") != null) {
			loginUser = (User) httpSession.getAttribute("LOGIN");
		}

		ErEvent<Es112MtmdaRecept> erEvent = new ErEvent<Es112MtmdaRecept>();
		SimpleDateFormat format;
		format = new SimpleDateFormat("yyyyMMdd24HHmmss");
		String date = nonNull(es112MtmdaRecept) ? (nonNull(es112MtmdaRecept.getReceptPrcsYmdHms()) ? stringCustom(es112MtmdaRecept.getReceptPrcsYmdHms(), 4) : format.format(es112MtmdaRecept.getInserted())) : null;
		erEvent.setEventType(flag ? 1 : 0);
		erEvent.setEventYmdhms(date);
		erEvent.setEventStatus(flag ? 1 : 0);
		erEvent.setUserId(loginUser == null ? "test" : loginUser.getId());
		erEvent.setServiceId(nonNull(es112MtmdaRecept) ? (nonNull(es112MtmdaRecept.getReceptId()) ? es112MtmdaRecept.getReceptId() : null) : null);
		erEvent.setServiceType("112A");
		erEvent.setUseClass(1);
		erEvent.setInserted(new Date());
		erEvent.setInsertedId(nonNull(es112MtmdaRecept) ? (nonNull(es112MtmdaRecept.getInsertedId()) ? es112MtmdaRecept.getInsertedId() : null) : null);
		erEvent.setInsertedIp(NetWorkUtils.getClientIp(req));

		ErEvent<Es112MtmdaRecept> result = (ErEvent<Es112MtmdaRecept>) erEventService.insertOne(erEvent);

		if (nonNull(result) && nonNull(es112MtmdaRecept) && flag) {
			try {

				try {
					ModelMapper mapper = ModelMapperUtils.getModelMapper();

					Type type = new TypeToken<ErEventDto<Es112MtmdaRecept>>() {
					}.getType();

					if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
						mapper.addMappings(new MappingUtils());
					}

					ErEventDto<Es112MtmdaRecept> destination = mapper.map(erEvent, type);

					destination.setContent(es112MtmdaRecept);

					Map map = Util.convertObjectToMap(destination);

					WebSocket.sendBroadCastObj(map);
				} catch (Exception e) {
					// TODO: handle exception
					LOG.info(e.getMessage());
				}

			} catch (Exception e) {
				LOG.debug(e.getMessage());
			}
			return true;
		} else {
			return false;
		}
	}

	public SetRecvNoDto task003(SetRecvNo setRecvNo, HttpServletRequest req) {

		Es112MtmdaRecept es112MtmdaRecept;

		SetRecvNoDto result = new SetRecvNoDto();

		try {
			if (nonNull(setRecvNo)) {
				if (nonNull(setRecvNo.getCreNo())) {
					es112MtmdaRecept = getOneByEventNo(setRecvNo.getCreNo());
					if (nonNull(es112MtmdaRecept)) {
						if (nonNull(setRecvNo.getRecvNo())) {
							if (nonNull(setRecvNo.getRecvYmdHms())) {
								String date = stringCustom(setRecvNo.getRecvYmdHms(), 1);
								//주어진 값이 있고 사건접수 콜백일 경우 수집일자 변경
								es112MtmdaRecept.setReceptPrcsYmdHms(date);
								//사건 접수 일시 또한 생성- 컬럼항목 아님
//								es112MtmdaRecept.setRecvYmdHms(date);
							} else {
								//주어진 값이 없는 경우
								Date current = new Date();
								SimpleDateFormat transFormat = new SimpleDateFormat("yyyyMMddHHmmss");
								String date = transFormat.format(current);
								date = stringCustom(date, 1);

								es112MtmdaRecept.setReceptPrcsYmdHms(date);
							}
							es112MtmdaRecept.setRecvNo(setRecvNo.getRecvNo());

							es112MtmdaReceptRepository.update(es112MtmdaRecept);
							result.setrMsg('0');

//							Boolean check = insertEvent(es112MtmdaRecept, req, true);
//							if (!check) {
//								insertEvent(es112MtmdaRecept, req, false);
//							}
						} else {
							LOG.info("problem recvNo null");
							result.setrMsg('1');
							insertEvent(es112MtmdaRecept, req, false);
						}
					} else {
						LOG.info("problem recept object null");
						result.setrMsg('1');
						insertEvent(es112MtmdaRecept, req, false);
					}
				} else {
					LOG.info("problem creNo null");
					result.setrMsg('1');
					insertEvent(null, req, false);
				}
			} else {
				LOG.info("problem recvNo object null");
				result.setrMsg('1');
				insertEvent(null, req, false);
			}
		} catch (Exception e) {
			LOG.debug(e.getMessage());
			insertEvent(null, req, false);
		}
		return result;
	}

	private String dateToStringCustom(Date date, int opt) {
		if (isNull(date) || isNull(opt)) {
			return null;
		}
		
		String result = null; 
		
		SimpleDateFormat format;

		switch (opt) {
		case 2:
			format = new SimpleDateFormat("yyyyMMdd");
			break;
		case 4:
			format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
			break;
		default:
			format = new SimpleDateFormat("yyyyMMddHHmmss");
			break;
		}

		result = format.format(date);

		return result;
	}
	
	private String stringCustom(String str, int opt) {
		if (isNull(str) || isNull(opt)) {
			return null;
		}
		List<Character> filter = str.chars().mapToObj(c -> (char) c).collect(Collectors.toList());

		for (int i = 0; i < filter.size(); i++) {
			if (filter.get(i).equals(' ') || filter.get(i).equals('-') || filter.get(i).equals(':') || filter.get(i).equals('/') || filter.get(i) == null) {
				filter.remove(i);
				i = 0;
			}
		}
		str = filter.stream().map(n -> String.valueOf(n)).collect(Collectors.joining());
		SimpleDateFormat transFormat;
		transFormat = opt == 2 ? new SimpleDateFormat("yyyyMMdd") : new SimpleDateFormat("yyyyMMddHHmmss");
		Date date = null;
		try {
			date = transFormat.parse(str);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		switch (opt) {
		case 1:
			break;
		case 2:
			transFormat = new SimpleDateFormat("yyyyMMdd");
			break;
		case 3:
			transFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			break;
		case 4:
			transFormat = new SimpleDateFormat("yyyyMMdd24HHmmss");
		default:
			break;
		}
		return transFormat.format(date);
	}

	private static Date dateCustom(Date date, int opt) {
		SimpleDateFormat format;

		switch (opt) {
		case 2:
			format = new SimpleDateFormat("yyyyMMdd");
			break;
		case 4:
			format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
			break;
		default:
			format = new SimpleDateFormat("yyyyMMddHHmmss");
			break;
		}

		String str = format.format(date);

		Date result = null;

		switch (opt) {
		case 2:
			format = new SimpleDateFormat("yyyyMMdd");
			break;
		case 3:
			format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			break;
		case 4:
			format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
			break;
		default:
			format = new SimpleDateFormat("yyyyMMddHHmmss");
			break;
		}

		try {
			result = format.parse(str);
			LOG.info("date : " + result.toString());
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return result;
	}

	public SetFileIdDto task005(SetFileId setFileId) {

		Date current = new Date();
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
		String date = format.format(current);

		Es112MtmdaReceptAtch es112MtmdaReceptAtch = null;
		Es112MtmdaRecept es112MtmdaRecept = null;
		SetFileIdDto result = new SetFileIdDto();

		if (nonNull(setFileId.getFileNm())) {
			es112MtmdaReceptAtch = es112MtmdaReceptAtchRepository.findByImgUrl(setFileId.getFileNm());
			if (nonNull(es112MtmdaReceptAtch)) {
				if (nonNull(setFileId.getFileId())) {
					es112MtmdaRecept = es112MtmdaReceptRepository.getOneByReceptId(es112MtmdaReceptAtch.getEs112MtmdaRecept().getReceptId());
					//recept 파일 아이디 처리일자 삽입 - 여러개 일때는 처리일자 삽입 않는다.
					if (nonNull(es112MtmdaRecept)) {
						if(es112MtmdaRecept.getImageSet() != null) {
							int count = 0;
							for(Es112MtmdaReceptAtch str : es112MtmdaRecept.getImageSet()) {
								if(str.getFileId() != null) {
									count ++;
								} else {
									if(setFileId.getFileNm().equals(str.getImgUrl()))
											count++;
								}
								if(es112MtmdaRecept.getImageSet().size() == count) {
									es112MtmdaRecept.setFileIdReturnYmdHms(date);
								}
							}
//							es112MtmdaRecept.setFileIdReturnYmdHms(date);
						}
						es112MtmdaReceptRepository.update(es112MtmdaRecept);
					} else {
						result.setrMsg('1');
					}
					es112MtmdaReceptAtch.setFileId(setFileId.getFileId());
					es112MtmdaReceptAtchRepository.update(es112MtmdaReceptAtch);
					result.setrMsg('0');
				} else {
					result.setrMsg('1');
				}
			} else {
				result.setrMsg('1');
			}
		} else {
			result.setrMsg('1');
		}

		return result;
	}

	public Es112MtmdaRecept rtnObject(Es112MtmdaRecept es112MtmdaRecept) {

		Date current = new Date();

		String date1 = es112MtmdaRecept.getReceptYmd();
		String date2 = es112MtmdaRecept.getImgStartYmdHms();
		String date3 = es112MtmdaRecept.getImgEndYmdHms();
		String date4 = es112MtmdaRecept.getReceptPrcsYmdHms();
		String date5 = es112MtmdaRecept.getFileIdReturnYmdHms();
		Date date6 = es112MtmdaRecept.getRgsDate();
		Date date7 = es112MtmdaRecept.getUpdDate();

		if (nonNull(es112MtmdaRecept.getReceptYmd())) {
			if (nonNull(date1)) {
				es112MtmdaRecept.setReceptYmd(stringCustom(date1, 2));
			}
			if (nonNull(date2)) {
				es112MtmdaRecept.setImgStartYmdHms(stringCustom(date2, 3));
			}
			if (nonNull(date3)) {
				es112MtmdaRecept.setImgEndYmdHms(stringCustom(date3, 3));
			}
			if (nonNull(date4)) {
				es112MtmdaRecept.setReceptPrcsYmdHms(stringCustom(date4, 1));
			}
			if (nonNull(date5)) {
				es112MtmdaRecept.setFileIdReturnYmdHms(stringCustom(date5, 1));
			}
			if (nonNull(date6)) {
				es112MtmdaRecept.setRgsDate(dateCustom(date6, 2));
			}
			if (nonNull(date7)) {
				es112MtmdaRecept.setUpdDate(dateCustom(date6, 1));
			}
		}
		//inserted and insertedid and insertedip - rgs_date, recept_nm, recept_telno
		es112MtmdaRecept.setInserted(current);
		es112MtmdaRecept.setRgsDate(current);

		return es112MtmdaRecept;

	}

	public SetReceptPrcsOkDto task002(SetReceptPrcsOk setReceptPrcsOk) {

		String date = stringCustom(setReceptPrcsOk.getRetYmdHms(), 1);
		SetReceptPrcsOkDto result = new SetReceptPrcsOkDto();
		String msg = "";

		LOG.info("date : " + date);
		List<Es112MtmdaRecept> list = (List<Es112MtmdaRecept>) es112MtmdaReceptRepository.findByReceptPrcsYmdHms(date).getData();

		if (nonNull(setReceptPrcsOk.getRetYmdHms())) {
			if (nonNull(list.size()) && !list.isEmpty()) {
				int size = list.size();
				String[] arr = new String[size];
				for (int i = 0; i < list.size(); i++) {
					try {
						list.get(i).setReceptPrcsYn('Y');
						//접수처리일시 기록을 위해서 테이블에 해당 컬럼 추가 한 후 업데이트 (2)
						list.get(i).setRetYmdHms2(date);
						//	                        list.get(i).setMtmda_orcs_state("04");
						es112MtmdaReceptRepository.update(list.get(i));
					} catch (Exception e) {
						msg = "update error - success [" + arr.length + "] : " + Arrays.toString(arr);
						result.setRetCode("500");
						result.setRetMsg(msg);
						//						response = Response.status(Response.Status.OK).entity(result).build();
						//						return response;
					}
					arr[i] = String.valueOf(list.get(i).getReceptId());
				}
				msg = "success (" + arr.length + ") : " + Arrays.toString(arr);
				result.setRetCode("200");
				result.setRetMsg(msg);
			} else {
				msg = "list null";
				result.setRetCode("500");
				result.setRetMsg(msg);
			}
		} else {
			msg = "date null";
			result.setRetCode("500");
			result.setRetMsg(msg);
		}

		return result;
	}

}
