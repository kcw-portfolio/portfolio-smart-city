package org.eclipse.dex.server.demo.smartcity.module.s119;

import static java.util.Objects.isNull;

import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.dex.server.demo.smartcity.base.models.Er119;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent.ErEventDto;
import org.eclipse.dex.server.demo.smartcity.base.services.Er119Service;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.eclipse.dex.server.demo.smartcity.module.parser.DataParser;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_Data119;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_Head;
import org.eclipse.dex.server.demo.smartcity.module.util.Util;
import org.eclipse.dex.server.demo.smartcity.module.ws.WebSocket;
import org.eclipse.dex.server.demo.utils.MappingUtils;
import org.eclipse.dex.server.demo.utils.ModelMapperUtils;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

@ChannelHandler.Sharable
public class NettySocketServerHandler_119 extends ChannelInboundHandlerAdapter {

	private static final Logger LOG = LoggerFactory.getLogger(NettySocketServerHandler_119.class);

	private String readMsg;
	private String res_msg;
	private Er119Service er119Service;
	private ErEventService erEventService;

	private String erSndNo;
	private String erSndId;
	private String erLoginYmdhms;
	private int erStatusCd;
	private String userIp;

	private SearchParam searchParam = new SearchParam();
	private Map mapForDup = new HashMap<>();

	public NettySocketServerHandler_119(Er119Service er119Service, ErEventService erEventService) {
		this.er119Service = er119Service;
		this.erEventService = erEventService;
		this.mapForDup.put("erId", "desc");
		this.searchParam.setSort(mapForDup);
	}

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

		readMsg = "";
		res_msg = "";

		readMsg = ((ByteBuf) msg).toString(Charset.forName("UTF8"));
		LOG.info("[스마트시티 통합플랫폼] 수신: " + readMsg.trim());

		// 데이터 파싱
		DataParser parser = new DataParser();
		IF_Head header = parser.getIF_Head(readMsg, "119");
		IF_Data119 data = parser.getIF_119(readMsg, header);

		userIp = Util.parseUserIp(ctx.channel().remoteAddress().toString());

		if (header.getIsSuccess() && data.getIsSuccess()) {
			LOG.info("[스마트시티 통합플랫폼] 파싱 성공");
			LOG.info(header.toString());
			LOG.info(data.toString());

			switch (Integer.parseInt(header.geteDocCode())) {
			case 99:
				// 로그인 처리
				serviceLogin(header, data);
				break;
			case 10:
				switch (Integer.parseInt(header.getProcessCode())) {
				case 10:
					// 관제 요청
					controlRequest(header, data, userIp);
					break;
				case 40:
					// 관제 정보수정
					controlUpdate(header, data, userIp);
					break;
				case 50:
					// 관제 해제
					controlRelease(header, data, userIp);
					break;
				case 91:
					// 서비스 종료
					serviceClose(header, data, userIp);
					break;
				}
				break;
			}

			// 1. 정상유무
			res_msg += "0"; // 정상, 에러 판단 필요
			// 2. 에러메세지
			res_msg += Util.makeForceStringLen100(""); // 임시
			// 3. End
			res_msg += ";";
		} else {
			// 1. 정상유무
			res_msg += "1"; // 정상, 에러 판단 필요
			// 2. 에러메세지
			res_msg += Util.makeForceStringLen100(header.getErrorMsgEng()); // 한글 2바이트이므로 영어로만!
			// 3. End
			res_msg += ";";

			// 4. 이벤트 에러 로그 등록
			ErEvent<Er119> erEvent = new ErEvent<Er119>();
			// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
			erEvent.setEventStatus(0);
			// 이벤트 종류 - 1.이벤트 2.에러 3.기타
			erEvent.setEventType(2);
			// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 /
			// DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
			erEvent.setServiceType("119F");
			// 디폴트
			erEvent.setUseClass(1);
			erEvent.setInserted(new Date());
			erEvent.setInsertedIp(userIp);
			erEvent.setNote(header.getErrorMsg());

			erEventService.insertOne(erEvent);
		}

		LOG.info("[스마트시티 통합플랫폼] 송신: " + res_msg);
		sendMsg(ctx, res_msg);
	}

	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
		cause.printStackTrace();
		ctx.close();
	}

	public void sendMsg(ChannelHandlerContext ctx, String readMsg) {
		ByteBuf msgBuf = Unpooled.buffer();
		msgBuf.writeBytes(readMsg.getBytes());
		ctx.writeAndFlush(msgBuf);
	}

	public void serviceLogin(IF_Head header, IF_Data119 data) {
		/*
		 * 로그인 및 로그 테이블로 정보 등록하는 방식으로 변경 ER119 er = new ER119(); // 송신번호
		 * er.setEr_snd_no(data.getSendingNumber()); // 전송자 아이디
		 * er.setEr_snd_id(data.getUserID()); // 로그인 일시
		 * er.setEr_login_ymdhms(data.getDLoginDate()); // 진행구분 코드
		 * er.setEr_status_cd(Integer.parseInt(header.getProcessCode())); // 법정동 코드
		 * er.setEr_loc_cd(data.getBjdCodeSiDo()); er119Service.insert(er);
		 */
//		this.erSndNo = data.getSendingNumber();
//		this.erSndId = data.getUserID();
//		this.erLoginYmdhms = data.getdLoginDate();
//		this.erStatusCd = Integer.parseInt(header.getProcessCode());
	}

	public void controlRequest(IF_Head header, IF_Data119 data, String userIp) throws JsonProcessingException {

		Er119 er = new Er119();
		// 진행구분일시
		er.setErPrYmdhms_1(header.gethLoginDate());
		// 진행구분코드
		er.setErStatusCd(Integer.parseInt(header.getProcessCode()));
		// 전문구분코드
		er.setErStatusPrCd(Integer.parseInt(header.geteDocCode()));
		// 발생번호
		er.setErNo(data.getSendingNumber());
		// 종별명
		er.setErTypeNm(data.getType());
		// 종별세부명
		er.setErTypeDetailNm(data.getDetailType());
		// 발생위치(경도)
		er.setErLongitude(Double.parseDouble(data.getEventLongitude()));
		// 발생위치(위도)
		er.setErLatitude(Double.parseDouble(data.getEventLatitude()));
		// 발생위치명(전체주소)
		er.setErLoc(data.getLocationName());
		// 법정동 코드
		er.setErLocCd(data.getBjdCodeSiDo());
		// 발생일시
		er.setErOcYmdhms(data.getdLoginDate());
		// 전송자 아이디
		er.setErSndId(data.getUserID());

		// 로그인 정보 4개
		er.setErSndNo(data.getSendingNumber());
		er.setErSndId(data.getUserID());
		er.setErLoginYmdhms(data.getdLoginDate());
		er.setErStatusCd(Integer.parseInt(header.getProcessCode()));

		// domain의 dataType 오류가 발생하는 경우 직접 session 제어를 통해 해결 가능
		// 하지만, getFilterJsonString()를 통해서도 간단 해결 가능
//    	 User user2 = erUserService.test(data.getUserID());

		// 디폴트
		er.setUseClass(1);
		er.setInserted(new Date());
		er.setInsertedIp(userIp);

		Er119 new_er = er119Service.insertOne(er);

		if (new_er != null) {
			ErEvent<Er119> erEvent = new ErEvent<Er119>();
			// 이벤트 종류 - 1.이벤트 2.에러 3.기타
			erEvent.setEventType(1);
			// 이벤트 발생 시간
			erEvent.setEventYmdhms(er.getErOcYmdhms());
			// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
			erEvent.setEventStatus(1);
			// 사용자 계정
			erEvent.setUserId(data.getUserID());
			// 사용자 IP
			erEvent.setUserIp(userIp);
			// 서비스 번호
			erEvent.setServiceId(er.getErId());
			// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 /
			// DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
			erEvent.setServiceType("119F");
			// 이벤트 목록에서 이벤트 구별을 위한 발생번호 또는 송신번호 기록
			erEvent.setOcNo(er.getErSndNo());
			// 디폴트
			erEvent.setUseClass(1);
			erEvent.setInserted(new Date());
			erEvent.setInsertedIp(userIp);

			erEvent.setContent(new_er);

			erEventService.insertOne(erEvent);

			ModelMapper mapper = ModelMapperUtils.getModelMapper();

			Type type = new TypeToken<ErEventDto<Er119>>() {
			}.getType();

			if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
				mapper.addMappings(new MappingUtils());
			}

			ErEventDto<Er119> destination = mapper.map(erEvent, type);

			destination.setContent(new_er);

			Map map = Util.convertObjectToMap(destination);

			WebSocket.sendBroadCastObj(map);

		}

	}

	public void controlUpdate(IF_Head header, IF_Data119 data, String userIp) {

		// 중복되는 샘플 데이터를 받기 위한 처리
		// Er119 er = er119Service.findOneByErNo(data.getSendingNumber());
		ResultDataTable rs = er119Service.findAllByErNo(data.getSendingNumber(), searchParam);
		Er119 er = (Er119) rs.data.get(0);

		// 진행구분일시
		er.setErPrYmdhms_2(header.gethLoginDate());
		// 진행구분코드
		er.setErStatusCd(Integer.parseInt(header.getProcessCode()));
		// 전문구분코드
		er.setErStatusPrCd(Integer.parseInt(header.geteDocCode()));
		// 발생번호
		er.setErNo(data.getSendingNumber());
		// 종별명
		er.setErTypeNm(data.getType());
		// 종별세부명
		er.setErTypeDetailNm(data.getDetailType());
		// 발생위치(경도)
		er.setErLongitude(Double.parseDouble(data.getEventLongitude()));
		// 발생위치(위도)
		er.setErLatitude(Double.parseDouble(data.getEventLatitude()));
		// 발생위치명(전체주소)
		er.setErLoc(data.getLocationName());
		// 법정동 코드
		er.setErLocCd(data.getBjdCodeSiDo());
		// 발생일시
		er.setErOcYmdhms(data.getdLoginDate());
		// 전송자 아이디
		er.setErSndId(data.getUserID());

		// 로그인 정보 4개
		er.setErSndNo(data.getSendingNumber());
		er.setErSndId(data.getUserID());
		er.setErLoginYmdhms(data.getdLoginDate());
		er.setErStatusCd(Integer.parseInt(header.getProcessCode()));

		// 디폴트
		er.setUseClass(1);
		er.setUpdated(new Date());
		er.setUpdatedIp(userIp);

		er119Service.update(er);

		ErEvent<Er119> erEvent = new ErEvent<Er119>();
		// 이벤트 발생 시간
		erEvent.setEventYmdhms(er.getErOcYmdhms());
		// 이벤트 종류 - 1.이벤트 2.에러 3.기타
		erEvent.setEventType(1);
		// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
		erEvent.setEventStatus(3);
		// 사용자 계정
		erEvent.setUserId(data.getUserID());
		// 사용자 아이피
		erEvent.setUserIp(userIp);
		// 서비스 번호
		erEvent.setServiceId(er.getErId());
		// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 /
		// DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
		erEvent.setServiceType("119F");
		// 이벤트 목록에서 이벤트 구별을 위한 발생번호 또는 송신번호 기록
		erEvent.setOcNo(er.getErSndNo());
		// 디폴트
		erEvent.setUseClass(1);
		erEvent.setInserted(new Date());
		erEvent.setInsertedIp(userIp);

		erEvent.setContent(er);

		erEventService.insertOne(erEvent);

		ModelMapper mapper = ModelMapperUtils.getModelMapper();

		Type type = new TypeToken<ErEventDto<Er119>>() {
		}.getType();

		if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}

		ErEventDto<Er119> destination = mapper.map(erEvent, type);
		
		destination.setContent(er);

		Map map = Util.convertObjectToMap(destination);

		WebSocket.sendBroadCastObj(map);
	}

	public void controlRelease(IF_Head header, IF_Data119 data, String userIp) throws JsonProcessingException {

		// 중복되는 샘플 데이터를 받기 위한 처리
		// Er119 er = er119Service.findOneByErNo(data.getSendingNumber());
		ResultDataTable rs = er119Service.findAllByErNo(data.getSendingNumber(), searchParam);
		Er119 er = (Er119) rs.data.get(0);

		// 진행구분일시
		er.setErPrYmdhms_3(header.gethLoginDate());
		// 진행구분코드
		er.setErStatusCd(Integer.parseInt(header.getProcessCode()));
		// 전문구분코드
		er.setErStatusPrCd(Integer.parseInt(header.geteDocCode()));
		// 발생번호
		er.setErNo(data.getSendingNumber());
		// 종별명
		er.setErTypeNm(data.getType());
		// 종별세부명
		er.setErTypeDetailNm(data.getDetailType());
		// 발생위치(경도)
		er.setErLongitude(Double.parseDouble(data.getEventLongitude()));
		// 발생위치(위도)
		er.setErLatitude(Double.parseDouble(data.getEventLatitude()));
		// 발생위치명(전체주소)
		er.setErLoc(data.getLocationName());
		// 법정동 코드
		er.setErLocCd(data.getBjdCodeSiDo());
		// 발생일시
		er.setErOcYmdhms(data.getdLoginDate());
		// 전송자 아이디
		er.setErSndId(data.getUserID());

		// 로그인 정보 4개
		er.setErSndNo(data.getSendingNumber());
		er.setErSndId(data.getUserID());
		er.setErLoginYmdhms(data.getdLoginDate());
		er.setErStatusCd(Integer.parseInt(header.getProcessCode()));

		// 디폴트
		er.setUseClass(1);
		er.setUpdated(new Date());
		er.setUpdatedIp(userIp);

		er119Service.update(er);

		ErEvent<Er119> erEvent = new ErEvent<Er119>();
		// 이벤트 발생 시간
		erEvent.setEventYmdhms(er.getErOcYmdhms());
		// 이벤트 종류 - 1.이벤트 2.에러 3.기타
		erEvent.setEventType(1);
		// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
		erEvent.setEventStatus(4);
		// 사용자 계정
		erEvent.setUserId(data.getUserID());
		// 사용자 아이피
		erEvent.setUserIp(userIp);
		// 서비스 번호
		erEvent.setServiceId(er.getErId());
		// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 /
		// DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
		erEvent.setServiceType("119F");
		// 이벤트 목록에서 이벤트 구별을 위한 발생번호 또는 송신번호 기록
		erEvent.setOcNo(er.getErSndNo());
		// 디폴트
		erEvent.setUseClass(1);
		erEvent.setInserted(new Date());
		erEvent.setInsertedIp(userIp);

		erEvent.setContent(er);

		erEventService.insertOne(erEvent);

		ModelMapper mapper = ModelMapperUtils.getModelMapper();

		Type type = new TypeToken<ErEventDto<Er119>>() {
		}.getType();

		if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}

		ErEventDto<Er119> destination = mapper.map(erEvent, type);
		
		destination.setContent(er);

		Map map = Util.convertObjectToMap(destination);

		WebSocket.sendBroadCastObj(map);
	}

	public void serviceClose(IF_Head header, IF_Data119 data, String userIp) {

		// 중복되는 샘플 데이터를 받기 위한 처리
		// Er119 er = er119Service.findOneByErNo(data.getSendingNumber());
		ResultDataTable rs = er119Service.findAllByErNo(data.getSendingNumber(), searchParam);
		Er119 er = (Er119) rs.data.get(0);

		// 진행구분일시
		er.setErPrYmdhms_4(header.gethLoginDate());
		// 진행구분코드
		er.setErStatusCd(Integer.parseInt(header.getProcessCode()));
		// 전문구분코드
		er.setErStatusPrCd(Integer.parseInt(header.geteDocCode()));
		// 발생번호
		er.setErNo(data.getSendingNumber());
		// 종별명
		er.setErTypeNm(data.getType());
		// 종별세부명
		er.setErTypeDetailNm(data.getDetailType());
		// 발생위치(경도)
		er.setErLongitude(Double.parseDouble(data.getEventLongitude()));
		// 발생위치(위도)
		er.setErLatitude(Double.parseDouble(data.getEventLatitude()));
		// 발생위치명(전체주소)
		er.setErLoc(data.getLocationName());
		// 법정동 코드
		er.setErLocCd(data.getBjdCodeSiDo());
		// 발생일시
		er.setErOcYmdhms(data.getdLoginDate());
		// 전송자 아이디
		er.setErSndId(data.getUserID());

		// 로그인 정보 4개
		er.setErSndNo(data.getSendingNumber());
		er.setErSndId(data.getUserID());
		er.setErLoginYmdhms(data.getdLoginDate());
		er.setErStatusCd(Integer.parseInt(header.getProcessCode()));

		// 디폴트
		er.setUseClass(1);
		er.setUpdated(new Date());
		er.setUpdatedIp(userIp);

		er119Service.update(er);

		ErEvent<Er119> erEvent = new ErEvent<Er119>();
		// 이벤트 발생 시간
		erEvent.setEventYmdhms(er.getErOcYmdhms());
		// 이벤트 종류 - 1.이벤트 2.에러 3.기타
		erEvent.setEventType(1);
		// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
		erEvent.setEventStatus(2);
		// 사용자 계정
		erEvent.setUserId(data.getUserID());
		// 사용자 아이피
		erEvent.setUserIp(userIp);
		// 서비스 번호
		erEvent.setServiceId(er.getErId());
		// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 /
		// DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
		erEvent.setServiceType("119F");
		// 이벤트 목록에서 이벤트 구별을 위한 발생번호 또는 송신번호 기록
		erEvent.setOcNo(er.getErSndNo());
		// 디폴트
		erEvent.setUseClass(1);
		erEvent.setInserted(new Date());
		erEvent.setInsertedIp(userIp);

		erEvent.setContent(er);

		erEventService.insertOne(erEvent);

		ModelMapper mapper = ModelMapperUtils.getModelMapper();

		Type type = new TypeToken<ErEventDto<Er119>>() {
		}.getType();

		if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}

		ErEventDto<Er119> destination = mapper.map(erEvent, type);
		
		destination.setContent(er);

		Map map = Util.convertObjectToMap(destination);

		WebSocket.sendBroadCastObj(map);

	}

}
