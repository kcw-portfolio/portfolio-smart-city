package org.eclipse.dex.server.demo.smartcity.module.s112v;

import static java.util.Objects.isNull;

import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.dex.server.demo.smartcity.base.models.Er112v;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent.ErEventDto;
import org.eclipse.dex.server.demo.smartcity.base.services.Er112vService;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.eclipse.dex.server.demo.smartcity.module.parser.DataParser;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_Data112V;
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
public class NettySocketServerHandler_112v extends ChannelInboundHandlerAdapter {
	
	private static final Logger LOG = LoggerFactory.getLogger(NettySocketServerHandler_112v.class);

    private String readMsg;
    private String res_msg;

    private Er112vService er112vService;
    private ErEventService erEventService;
    private String userIp;
    
	private SearchParam searchParam = new SearchParam();
	private Map mapForDup = new HashMap<>();
    
    ModelMapper mapper = new ModelMapper();

    public NettySocketServerHandler_112v(Er112vService er112vService, ErEventService erEventService) {
        this.er112vService = er112vService;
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
        IF_Head header = parser.getIF_Head(readMsg, "112v");
        IF_Data112V data = parser.getIF_112v(readMsg, header);
        
        userIp = Util.parseUserIp(ctx.channel().remoteAddress().toString());

        if (header.getIsSuccess() && data.getIsSuccess()) {
        	LOG.info("[스마트시티 통합플랫폼] 파싱 성공");
        	LOG.info(header.toString());
        	LOG.info(data.toString());

            switch (Integer.parseInt(header.geteDocCode())) {
                case 10:
                    switch (Integer.parseInt(header.getProcessCode())) {
                        case 10:
                            // 영상정보 요청
                            er112vRequest(header, data, userIp);
                            break;
                        case 40:
                            // 영상정보 수정요청
                            er112vModify(header, data, userIp);
                            break;
                        case 50:
                            // 영상정보 해제
                            er112vUnbind(header, data, userIp);
                            break;
                        case 91:
                            // 영상정보 종료
                            er112vTerminate(header, data, userIp);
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
            res_msg += Util.makeForceStringLen100(header.getErrorMsgEng()); // 112v는 오류시 메시지X
            // 3. End
            res_msg += ";";
            
            // 4. 이벤트 에러 로그 등록
            ErEvent<Er112v> erEvent = new ErEvent<Er112v>();
			// 이벤트 종류 - 1.이벤트 2.에러 3.기타
			erEvent.setEventType(2);
        	// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
            erEvent.setEventStatus(0);
        	// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 / DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
        	erEvent.setServiceType("112B");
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

	public void er112vRequest(IF_Head header, IF_Data112V data, String userIp) throws JsonProcessingException {
    	
        Er112v er112v = new Er112v();
        // 전문구분코드
 		er112v.setErStatusPrCd(Integer.parseInt(header.geteDocCode()));
        // 진행구분코드
        er112v.setErStatusCd(Integer.parseInt(header.getProcessCode()));
        // 사건번호
        er112v.setErCaseNo(data.getEventNumber());
        // 사고등급
        er112v.setErCaseClass(data.getEventGrade());
        // 사고유형
        er112v.setErCaseType(data.getEventType());
        // 사고지점위치(경도)
        er112v.setErLatitude(Double.parseDouble(data.getEventLatitude()));
        // 사고지점위치(위도)
        er112v.setErLongitude(Double.parseDouble(data.getEventLongitude()));
        // 사고지점전체주소
        er112v.setErLoc(data.getEventAddress());
        // 지역코드
        er112v.setErLocCd(data.getAreaCode());
        // 사건발생일시
        er112v.setErOcYmdhms(data.getEventOccurDate());
        // 사용자 아이디
        er112v.setErSndId(data.getUserID());

    	// 디폴트
    	er112v.setUseClass(1);
    	er112v.setInserted(new Date());
    	er112v.setInsertedIp(userIp);
    	
    	Er112v new_er112v = er112vService.insertOne(er112v);
    	
        if (new_er112v != null) {
        	
        	ErEvent<Er112v> erEvent = new ErEvent<Er112v>();
        	// 이벤트 발생 시간
        	erEvent.setEventYmdhms(er112v.getErOcYmdhms());
			// 이벤트 종류 - 1.이벤트 2.에러 3.기타
			erEvent.setEventType(1);
        	// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
        	erEvent.setEventStatus(1);
        	// 사용자 계정
    		erEvent.setUserId(data.getUserID());
        	// 사용자 IP
        	erEvent.setUserIp(userIp);
        	// 서비스 번호
        	erEvent.setServiceId(er112v.getErId());
        	// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 / DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
        	erEvent.setServiceType("112B");
			// 이벤트 목록에서 이벤트 구별을 위한 발생번호 또는 송신번호 기록
			erEvent.setOcNo(er112v.getErCaseNo());
        	// 디폴트
        	erEvent.setUseClass(1);
        	erEvent.setInserted(new Date());
        	erEvent.setInsertedIp(userIp);
        	
            erEvent.setContent(new_er112v);
            
            erEventService.insertOne(erEvent);
            
            Type type = new TypeToken<ErEventDto<Er112v>>() {}.getType();
			
			if(isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
				mapper.addMappings(new MappingUtils());
			}
			
			ErEventDto<Er112v> destination = mapper.map(erEvent, type);
			
			destination.setContent(new_er112v);
            
			Map map = Util.convertObjectToMap(destination);
			
            WebSocket.sendBroadCastObj(map);
        }
        
    }
	
	public void er112vModify(IF_Head header, IF_Data112V data, String userIp) throws JsonProcessingException {
		
    	// 중복되는 샘플 데이터를 받기 위한 처리
    	// Er112v er112v = er112vService.findOneByErCaseNo(data.getEventNumber());
    	ResultDataTable rs = er112vService.findAllByErCaseNo(data.getEventNumber(), searchParam);
    	Er112v er112v = (Er112v) rs.data.get(0);
		
        // 전문구분코드
 		er112v.setErStatusPrCd(Integer.parseInt(header.geteDocCode()));
        // 진행구분코드
        er112v.setErStatusCd(Integer.parseInt(header.getProcessCode()));
        // 사건번호
        er112v.setErCaseNo(data.getEventNumber());
        // 사고등급
        er112v.setErCaseClass(data.getEventGrade());
        // 사고유형
        er112v.setErCaseType(data.getEventType());
        // 사고지점위치(경도)
        er112v.setErLatitude(Double.parseDouble(data.getEventLatitude()));
        // 사고지점위치(위도)
        er112v.setErLongitude(Double.parseDouble(data.getEventLongitude()));
        // 사고지점전체주소
        er112v.setErLoc(data.getEventAddress());
        // 지역코드
        er112v.setErLocCd(data.getAreaCode());
        // 사건발생일시
        er112v.setErOcYmdhms(data.getEventOccurDate());
        // 사용자 아이디
        er112v.setErSndId(data.getUserID());

    	// 디폴트
    	er112v.setUseClass(1);
    	er112v.setUpdated(new Date());
    	er112v.setUpdatedIp(userIp);
    	
    	er112vService.update(er112v);
    	
    	ErEvent<Er112v> erEvent = new ErEvent<Er112v>();
    	// 이벤트 발생 시간
    	erEvent.setEventYmdhms(er112v.getErOcYmdhms());
		// 이벤트 종류 - 1.이벤트 2.에러 3.기타
		erEvent.setEventType(1);
    	// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
    	erEvent.setEventStatus(3);
    	// 사용자 계정
		erEvent.setUserId(data.getUserID());
    	// 사용자 IP
    	erEvent.setUserIp(userIp);
    	// 서비스 번호
    	erEvent.setServiceId(er112v.getErId());
    	// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 / DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
    	erEvent.setServiceType("112B");
		// 이벤트 목록에서 이벤트 구별을 위한 발생번호 또는 송신번호 기록
		erEvent.setOcNo(er112v.getErCaseNo());
    	// 디폴트
    	erEvent.setUseClass(1);
    	erEvent.setInserted(new Date());
    	erEvent.setInsertedIp(userIp);
    	
    	erEvent.setContent(er112v);
    	
        erEventService.insertOne(erEvent);
        
        ModelMapper mapper = ModelMapperUtils.getModelMapper();
        
        Type type = new TypeToken<ErEventDto<Er112v>>() {}.getType();
		
		if(isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}
		
		ErEventDto<Er112v> destination = mapper.map(erEvent, type);
		
		destination.setContent(er112v);
        
		Map map = Util.convertObjectToMap(destination);
		
        WebSocket.sendBroadCastObj(map);
        
    }
	
	public void er112vUnbind(IF_Head header, IF_Data112V data, String userIp) throws JsonProcessingException {

    	// 중복되는 샘플 데이터를 받기 위한 처리
    	// Er112v er112v = er112vService.findOneByErCaseNo(data.getEventNumber());
    	ResultDataTable rs = er112vService.findAllByErCaseNo(data.getEventNumber(), searchParam);
    	Er112v er112v = (Er112v) rs.data.get(0);
		
        // 전문구분코드
 		er112v.setErStatusPrCd(Integer.parseInt(header.geteDocCode()));
        // 진행구분코드
        er112v.setErStatusCd(Integer.parseInt(header.getProcessCode()));
        // 사건번호
        er112v.setErCaseNo(data.getEventNumber());
        // 사고등급
        er112v.setErCaseClass(data.getEventGrade());
        // 사고유형
        er112v.setErCaseType(data.getEventType());
        // 사고지점위치(경도)
        er112v.setErLatitude(Double.parseDouble(data.getEventLatitude()));
        // 사고지점위치(위도)
        er112v.setErLongitude(Double.parseDouble(data.getEventLongitude()));
        // 사고지점전체주소
        er112v.setErLoc(data.getEventAddress());
        // 지역코드
        er112v.setErLocCd(data.getAreaCode());
        // 사건발생일시
        er112v.setErOcYmdhms(data.getEventOccurDate());
        // 사용자 아이디
        er112v.setErSndId(data.getUserID());

    	// 디폴트
    	er112v.setUseClass(1);
    	er112v.setUpdated(new Date());
    	er112v.setUpdatedIp(userIp);
    	
    	er112vService.update(er112v);
    	
    	ErEvent<Er112v> erEvent = new ErEvent<Er112v>();
    	// 이벤트 발생 시간
    	erEvent.setEventYmdhms(er112v.getErOcYmdhms());
		// 이벤트 종류 - 1.이벤트 2.에러 3.기타
		erEvent.setEventType(1);
    	// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
    	erEvent.setEventStatus(4);
    	// 사용자 계정
		erEvent.setUserId(data.getUserID());
    	// 사용자 IP
    	erEvent.setUserIp(userIp);
    	// 서비스 번호
    	erEvent.setServiceId(er112v.getErId());
    	// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 / DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
    	erEvent.setServiceType("112B");
		// 이벤트 목록에서 이벤트 구별을 위한 발생번호 또는 송신번호 기록
		erEvent.setOcNo(er112v.getErCaseNo());
    	// 디폴트
    	erEvent.setUseClass(1);
    	erEvent.setInserted(new Date());
    	erEvent.setInsertedIp(userIp);
    	
    	erEvent.setContent(er112v);
    	
        erEventService.insertOne(erEvent);
        
        ModelMapper mapper = ModelMapperUtils.getModelMapper();
        
        Type type = new TypeToken<ErEventDto<Er112v>>() {}.getType();
		
		if(isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}
		
		ErEventDto<Er112v> destination = mapper.map(erEvent, type);
		
		destination.setContent(er112v);
        
		Map map = Util.convertObjectToMap(destination);
		
        WebSocket.sendBroadCastObj(map);
    }

    public void er112vTerminate(IF_Head header, IF_Data112V data, String userIp) {
    	
    	// 중복되는 샘플 데이터를 받기 위한 처리
    	// Er112v er112v = er112vService.findOneByErCaseNo(data.getEventNumber());
    	ResultDataTable rs = er112vService.findAllByErCaseNo(data.getEventNumber(), searchParam);
    	Er112v er112v = (Er112v) rs.data.get(0);
        
        // 전문구분코드
 		er112v.setErStatusPrCd(Integer.parseInt(header.geteDocCode()));
        er112v.setErStatusCd(Integer.parseInt(header.getProcessCode()));
        er112v.setErCaseNo(data.getEventNumber());
        
    	// 디폴트
        er112v.setUseClass(1);
        er112v.setUpdated(new Date());
    	er112v.setUpdatedIp(userIp);
    	
        er112vService.update(er112v);
        
    	ErEvent<Er112v> erEvent = new ErEvent<Er112v>();
    	// 이벤트 발생 시간
    	erEvent.setEventYmdhms(er112v.getErOcYmdhms());
		// 이벤트 종류 - 1.이벤트 2.에러 3.기타
		erEvent.setEventType(1);
    	// 이벤트 상태 - 0.에러 1.발생 2.종료 3.수정 4.해제
    	erEvent.setEventStatus(2);
    	// 사용자 계정
		erEvent.setUserId(data.getUserID());
    	// 사용자 아이피
    	erEvent.setUserIp(userIp);
    	// 서비스 번호
    	erEvent.setServiceId(er112v.getErId());
    	// 서비스 종류 - 119F : 119 긴급출동 지원 / 112A : 112 긴급출동 지원 / 112B : 112 종합상황실 긴급영상 지원 / DSC : 사회적약자 지원 / DUC : 긴급재난상황 지원
    	erEvent.setServiceType("112B");
		// 이벤트 목록에서 이벤트 구별을 위한 발생번호 또는 송신번호 기록
		erEvent.setOcNo(er112v.getErCaseNo());
    	// 디폴트
    	erEvent.setUseClass(1);
    	erEvent.setInserted(new Date());
    	erEvent.setInsertedIp(userIp);
    	
		erEvent.setContent(er112v);
    	
        erEventService.insertOne(erEvent);
        
        ModelMapper mapper = ModelMapperUtils.getModelMapper();
        
        Type type = new TypeToken<ErEventDto<Er112v>>() {}.getType();
		
		if(isNull(mapper.getTypeMap(ErEvent.class, ErEventDto.class))) {
			mapper.addMappings(new MappingUtils());
		}
		
		ErEventDto<Er112v> destination = mapper.map(erEvent, type);
		
		destination.setContent(er112v);
        
		Map map = Util.convertObjectToMap(destination);
		
        WebSocket.sendBroadCastObj(map);
    }

}
