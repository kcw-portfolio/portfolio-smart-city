package org.eclipse.dex.server.demo.smartcity.module.social;

import static java.util.Objects.isNull;

import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.Map;

import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent.ErEventDto;
import org.eclipse.dex.server.demo.smartcity.base.models.Mg;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.eclipse.dex.server.demo.smartcity.base.services.MgService;
import org.eclipse.dex.server.demo.smartcity.module.parser.DataParser;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_DataSocial;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_Head;
import org.eclipse.dex.server.demo.smartcity.module.util.Util;
import org.eclipse.dex.server.demo.smartcity.module.ws.WebSocket;
import org.eclipse.dex.server.demo.utils.MappingUtils;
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
public class NettySocketServerHandler_Social extends ChannelInboundHandlerAdapter {

	private static final Logger LOG = LoggerFactory.getLogger(NettySocketServerHandler_Social.class);

	private String readMsg;
	private String res_msg;
	private MgService mgService;
	private ErEventService erEventService;
	private String userIp;

	public NettySocketServerHandler_Social(MgService mgService, ErEventService erEventService) {
		this.mgService = mgService;
		this.erEventService = erEventService;
	}

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

		readMsg = "";
		res_msg = "";

		readMsg = ((ByteBuf) msg).toString(Charset.forName("UTF8"));
		LOG.info("[스마트시티 통합플랫폼] 수신: " + readMsg.trim());

		// 데이터 파싱
		DataParser parser = new DataParser();
		IF_Head header = parser.getIF_Head(readMsg, "social");
		IF_DataSocial data = parser.getIF_social(readMsg, header);

		userIp = Util.parseUserIp(ctx.channel().remoteAddress().toString());

		if (header.getIsSuccess() && data.getIsSuccess()) {
			LOG.info("[스마트시티 통합플랫폼] 파싱 성공");
			LOG.info(header.toString());
			LOG.info(data.toString());

			switch (Integer.parseInt(header.geteDocCode())) {
			case 10:
				switch (Integer.parseInt(header.getProcessCode())) {
				case 10:
					// 로그인 처리
					socInfoReg(header, data, userIp);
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
			res_msg += Util.makeForceStringLen100(header.getErrorMsgEng()); // 임시
			// 3. End
			res_msg += ";";

			// 4. 이벤트 에러 로그 등록
			ErEvent<Mg> erEvent = new ErEvent<Mg>();
			// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
			erEvent.setEventStatus(0);
			// 이벤트 종류 - 1.이벤트 2.에러 3.기타
			erEvent.setEventType(2);
			// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 /
			// DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
			erEvent.setServiceType("DSC");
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

	public void socInfoReg(IF_Head header, IF_DataSocial data, String userIp) throws JsonProcessingException {

		Mg mg = new Mg();
		// 로그인 일시
		mg.setMgLoginYmdhms(header.gethLoginDate());
		// 발생번호
		mg.setMgOcId(data.getEventNumber());
		// 서비스유형
		mg.setMgStype(data.getServiceType());
		// 사건지점위치(경도)
		mg.setMgLatitude(Double.parseDouble(data.getEventLatitude()));
		// 사건지점위치(위도)
		mg.setMgLongitude(Double.parseDouble(data.getEventLongitude()));
		// 사건지점 전체주소
		mg.setMgLoc(data.getEventAddress());
		// 지역코드
		mg.setMgLocCd(data.getAreaCode());
		// Ref_ID
		mg.setMgRefId(data.getRefID());
		// 이름
		mg.setMgName(data.getwName());
		// 핸드폰 번호
		mg.setMgPhone(data.getwPhoneNum());
		// 출생일
		mg.setMgBirth(data.getwBirthDate());
		// 성별
		mg.setMgGender(data.getwGender());
		// 주소(본거지)
		mg.setMgAddress(data.getwAddress());
		// 보호자 이름
		mg.setMgGname(data.getgName());
		// 보호자 핸드폰
		mg.setMgGphone(data.getgPhoneNum());
		// 발생일시
		mg.setMgOcYmdhms(data.getEventOccurDate());
		// 이미지
		mg.setMgImg(data.getImage());
		// 신상정보
		mg.setMgPinfo(data.getwInformation());
		// 특이사항
		mg.setMgEtc(data.getNote());
		// 전송자 아이디
		mg.setMgSndId(data.getUserID());

		// 디폴트
		mg.setUseClass(1);
		mg.setInserted(new Date());
		mg.setInsertedIp(userIp);

		Mg new_mg = mgService.insertOne(mg);

		if (new_mg != null) {

			ErEvent<Mg> erEvent = new ErEvent<Mg>();
			// 이벤트 발생 시간
			erEvent.setEventYmdhms(mg.getMgOcYmdhms());
			// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
			erEvent.setEventStatus(1);
			// 이벤트 종류 - 1.이벤트 2.에러 3.기타
			erEvent.setEventType(1);
			// 사용자 계정
			erEvent.setUserId(data.getUserID());
			// 사용자 IP
			erEvent.setUserIp(userIp);
			// 서비스 번호
			erEvent.setServiceId(mg.getMgId());
			// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 /
			// DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
			erEvent.setServiceType("DSC");
			// 이벤트 목록에서 이벤트 구별을 위한 발생번호 기록
			erEvent.setOcNo(mg.getMgOcId());
			// 디폴트
			erEvent.setUseClass(1);
			erEvent.setInserted(new Date());
			erEvent.setInsertedIp(userIp);
			
			erEvent.setContent(mg);

			erEventService.insertOne(erEvent);
			
			ModelMapper mapper = new ModelMapper();

			Type type = new TypeToken<ErEventDto<Mg>>() {
			}.getType();

			if (isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
				mapper.addMappings(new MappingUtils());
			}

			ErEventDto<Mg> destination = mapper.map(erEvent, type);

			destination.setContent(mg);

			Map map = Util.convertObjectToMap(destination);

			WebSocket.sendBroadCastObj(map);

		}

	}

}
