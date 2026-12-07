package org.eclipse.dex.server.demo.smartcity.module.parser;

import java.text.SimpleDateFormat;

import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_Data112V;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_Data119;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_DataSocial;
import org.eclipse.dex.server.demo.smartcity.module.parser.model.IF_Head;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DataParser {

	private static final Logger LOG = LoggerFactory.getLogger(DataParser.class);

	String fieldSplitKey = "\u001E"; // 30
	String arraySplitKey = "\u001F"; // 31

	public IF_Head getIF_Head(String readMsg, String kind) {
		IF_Head ifHead = new IF_Head();
		try {
			// Header Parsing
			String head = readMsg.substring(0, 48);
			ifHead = extractHeader(ifHead, head);
			// Check Header
			checkHeader(ifHead, kind);
			// Result Setting
			ifHead.setIsSuccess(true);
		} catch (Exception e) {
			LOG.error(e.getMessage());
			ifHead.setIsSuccess(false);
		}
		return ifHead;
	}

	private IF_Head extractHeader(IF_Head ifHead, String head) {
		ifHead.seteDocCode(head.substring(0, 2));
		ifHead.setProcessCode(head.substring(2, 4));
		ifHead.sethLoginDate(head.substring(4, 18));
		ifHead.setTransmissionSystemCode(head.substring(18, 21));
		ifHead.setReceiveSystemCode(head.substring(21, 24));
		ifHead.setSendDate(head.substring(24, 38));
		ifHead.setDataLength(head.substring(38));
		return ifHead;
	}

	private void checkHeader(IF_Head ifHead, String kind) throws Exception {

		SimpleDateFormat sdf_ymdhms = new SimpleDateFormat("yyyyMMddHHmmss");
		sdf_ymdhms.setLenient(false);

		if (kind.equalsIgnoreCase("119")) {

			// 1. 전문구분코드
			if (ifHead.geteDocCode().equalsIgnoreCase("99")) {
				// 2. 진행구분코드
				if (!ifHead.getProcessCode().equalsIgnoreCase("99")) {
					ifHead.setErrorMsg("진행구분코드 등 발생유형이 잘못되었습니다");
					ifHead.setErrorMsgEng("progress delimiter code is fault");
					throw new Exception();
				}
			} else if (ifHead.geteDocCode().equalsIgnoreCase("10")) {
				// 2. 진행구분코드
				if (!ifHead.getProcessCode().equalsIgnoreCase("10") && !ifHead.getProcessCode().equalsIgnoreCase("40")
						&& !ifHead.getProcessCode().equalsIgnoreCase("50")
						&& !ifHead.getProcessCode().equalsIgnoreCase("91")) {
					ifHead.setErrorMsg("진행구분코드 등 발생유형이 잘못되었습니다");
					ifHead.setErrorMsgEng("progress delimiter code is fault");
					throw new Exception();
				}
			} else {
				ifHead.setErrorMsg("전문구분코드 등 발생유형이 잘못되었습니다");
				ifHead.setErrorMsgEng("specialized classification code is fault");
				throw new Exception();
			}

			// 4. 송신시스템코드
			if (!ifHead.getTransmissionSystemCode().equalsIgnoreCase("119")) {
				ifHead.setErrorMsg("송신시스템코드 등 발생유형이 잘못되었습니다");
				ifHead.setErrorMsgEng("sending system code is fault");
				throw new Exception();
			}

		} else if (kind.equalsIgnoreCase("112v")) {

			// 1. 전문구분코드
			if (ifHead.geteDocCode().equalsIgnoreCase("10")) {
				// 2. 진행구분코드
				if (!ifHead.getProcessCode().equalsIgnoreCase("10") && !ifHead.getProcessCode().equalsIgnoreCase("40")
						&& !ifHead.getProcessCode().equalsIgnoreCase("50")
						&& !ifHead.getProcessCode().equalsIgnoreCase("91")) {
					ifHead.setErrorMsg("진행구분코드 등 발생유형이 잘못되었습니다");
					ifHead.setErrorMsgEng("progress delimiter code is fault");
					throw new Exception();
				}
			} else {
				ifHead.setErrorMsg("전문구분코드 등 발생유형이 잘못되었습니다");
				ifHead.setErrorMsgEng("specialized classification code is fault");
				throw new Exception();
			}

			// 4. 송신시스템코드
			if (!ifHead.getTransmissionSystemCode().equalsIgnoreCase("112")) {
				ifHead.setErrorMsg("송신시스템코드 등 발생유형이 잘못되었습니다");
				ifHead.setErrorMsgEng("sending system code is fault");
				throw new Exception();
			}

		} else if (kind.equalsIgnoreCase("social")) {

			// 1. 전문구분코드
			if (ifHead.geteDocCode().equalsIgnoreCase("10")) {
				// 2. 진행구분코드
				if (ifHead.getProcessCode().equalsIgnoreCase("10")) {
					// 4. 송신시스템코드
					if (!ifHead.getTransmissionSystemCode().equalsIgnoreCase("WP1")) {
						// SKT - WP1
						ifHead.setErrorMsg("송신시스템코드 등 발생유형이 잘못되었습니다");
						ifHead.setErrorMsgEng("sending system code is fault");
						throw new Exception();
					}
				} else {
					ifHead.setErrorMsg("진행구분코드 등 발생유형이 잘못되었습니다");
					ifHead.setErrorMsgEng("progress delimiter code is fault");
					throw new Exception();
				}
			} else {
				ifHead.setErrorMsg("전문구분코드 등 발생유형이 잘못되었습니다");
				ifHead.setErrorMsgEng("specialized classification code is fault");
				throw new Exception();
			}

		}

		// 3. 진행구분일시 - 에러시 parseException
		try {
			sdf_ymdhms.parse(ifHead.gethLoginDate());
		} catch (Exception e) {
			ifHead.setErrorMsg("진행구분일시 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("date and time of progress is fault");
			throw new Exception();
		}
		
		// 5. 수신시스템코드
		if (!ifHead.getReceiveSystemCode().equalsIgnoreCase("UCP")) {
			ifHead.setErrorMsg("수신시스템코드 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("receiving system code is fault");
			throw new Exception();
		}
		
		// 6. 발송일시 - 에러시 parseException
		try {
			sdf_ymdhms.parse(ifHead.getSendDate());
		} catch (Exception e) {
			ifHead.setErrorMsg("발송일시 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("shipment date and time is fault");
			throw new Exception();
		}
		
		// 7. 데이터길이 - 에러시 parseException
		try {
			Integer.parseInt(ifHead.getDataLength());
		} catch (Exception e) {
			ifHead.setErrorMsg("데이터길이 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("data length is fault");
			throw new Exception();
		}
		
	}

	private String getBody(String str) {
		return str.substring(48);
	}

	public IF_Data119 getIF_119(String readMsg, IF_Head header) {
		IF_Data119 ifData119 = new IF_Data119();
		try {
			String body = getBody(readMsg);
			String[] bodyArray = body.split(fieldSplitKey);
			ifData119.setSendingNumber(bodyArray[0]);
			ifData119.setType(bodyArray[1]);
			ifData119.setDetailType(bodyArray[2]);
			ifData119.setEventLongitude(bodyArray[3]);
			ifData119.setEventLatitude(bodyArray[4]);
			ifData119.setLocationName(bodyArray[5]);
			ifData119.setBjdCodeSiDo(bodyArray[6]);
			ifData119.setdLoginDate(bodyArray[7]);
			ifData119.setUserID(bodyArray[8]);
			checkBody119(ifData119, header, body.trim());
			ifData119.setIsSuccess(true);
		} catch (Exception e) {
			LOG.error(e.getMessage());
			e.printStackTrace();
			ifData119.setIsSuccess(false);
		}
		return ifData119;
	}

	private void checkBody119(IF_Data119 ifData119, IF_Head ifHead, String body) throws Exception {
//		int bodyLength = Integer.parseInt(ifHead.getDataLength());
//		System.out.println(bodyLength + ", " + body.length());
//		if (bodyLength != body.length()) {
//			ifHead.setErrorMsg("데이터길이 등 발생유형이 잘못되었습니다");
//			ifHead.setErrorMsgEng("data length is fault");
//			throw new Exception();
//		}
		if (body.equals(";") || body == null) {
			ifHead.setErrorMsg("데이터길이 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("data length is fault");
			System.out.println("data length is fault");
			throw new Exception();
		}
		if (!ifData119.getUserID().equalsIgnoreCase("user119")) {
			ifHead.setErrorMsg("전송자 아이디 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("sender id is fault");
			System.out.println("sender id is fault");
			throw new Exception();
		}
	}

	public IF_Data112V getIF_112v(String readMsg, IF_Head header) {
		IF_Data112V ifData112 = new IF_Data112V();
		try {
			String body = getBody(readMsg);
			String[] bodyArray = body.split(fieldSplitKey);
			ifData112.setEventNumber(bodyArray[0]);
			ifData112.setEventGrade(bodyArray[1]);
			ifData112.setEventType(bodyArray[2]);
			ifData112.setEventLongitude(bodyArray[3]);
			ifData112.setEventLatitude(bodyArray[4]);
			ifData112.setEventAddress(bodyArray[5]);
			ifData112.setAreaCode(bodyArray[6]);
			ifData112.setEventOccurDate(bodyArray[7]);
			ifData112.setUserID(bodyArray[8]);
			checkBody112v(ifData112, header, body.trim());
			ifData112.setIsSuccess(true);
		} catch (Exception e) {
			LOG.error(e.getMessage());
			e.printStackTrace();
			ifData112.setIsSuccess(false);
		}
		return ifData112;
	}

	public IF_DataSocial getIF_social(String readMsg, IF_Head header) {
		IF_DataSocial ifDataSocial = new IF_DataSocial();
		try {
			String body = getBody(readMsg);
			String[] bodyArray = body.split(fieldSplitKey);
			ifDataSocial.setEventNumber(bodyArray[0]);
			ifDataSocial.setServiceType(bodyArray[1]);
			ifDataSocial.setEventLongitude(bodyArray[2]);
			ifDataSocial.setEventLatitude(bodyArray[3]);
			ifDataSocial.setEventAddress(bodyArray[4]);
			ifDataSocial.setAreaCode(bodyArray[5]);
			ifDataSocial.setRefID(bodyArray[6]);
			ifDataSocial.setwName(bodyArray[7]);
			ifDataSocial.setwPhoneNum(bodyArray[8]);
			ifDataSocial.setwBirthDate(bodyArray[9]);
			ifDataSocial.setwGender(bodyArray[10]);
			ifDataSocial.setwAddress(bodyArray[11]);
			ifDataSocial.setgName(bodyArray[12]);
			ifDataSocial.setgPhoneNum(bodyArray[13]);
			ifDataSocial.setEventOccurDate(bodyArray[14]);
			ifDataSocial.setImage(bodyArray[15]);
			ifDataSocial.setwInformation(bodyArray[16]);
			ifDataSocial.setNote(bodyArray[17]);
			ifDataSocial.setUserID(bodyArray[18]);
			checkBodySocial(ifDataSocial, header, body.trim());
			ifDataSocial.setIsSuccess(true);
		} catch (Exception e) {
			LOG.error(e.getMessage());
			e.printStackTrace();
			ifDataSocial.setIsSuccess(false);
		}
		return ifDataSocial;
	}

	private void checkBodySocial(IF_DataSocial ifDataSocial, IF_Head ifHead, String body) throws Exception {
//		int bodyLength = Integer.parseInt(ifHead.getDataLength());
//		if (bodyLength != body.length()) {
//			ifHead.setErrorMsg("데이터길이 등 발생유형이 잘못되었습니다");
//			ifHead.setErrorMsgEng("data length is fault");
//			throw new Exception();
//		}
		if (body.equals(";") || body == null) {
			ifHead.setErrorMsg("데이터길이 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("data length is fault");
			throw new Exception();
		}
		if (!ifDataSocial.getUserID().equalsIgnoreCase("SKT001")) {
			ifHead.setErrorMsg("전송자 아이디 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("sender id is fault");
			throw new Exception();
		}
	}
	
	private void checkBody112v(IF_Data112V ifData112v, IF_Head ifHead, String body) throws Exception {
//		int bodyLength = Integer.parseInt(ifHead.getDataLength());
//		if (bodyLength != body.length()) {
//			ifHead.setErrorMsg("데이터길이 등 발생유형이 잘못되었습니다");
//			ifHead.setErrorMsgEng("data length is fault");
//			throw new Exception();
//		}
		if (body.equals(";") || body == null) {
			ifHead.setErrorMsg("데이터길이 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("data length is fault");
			throw new Exception();
		}
		if (!ifData112v.getUserID().equalsIgnoreCase("user112")) {
			ifHead.setErrorMsg("전송자 아이디 등 발생유형이 잘못되었습니다");
			ifHead.setErrorMsgEng("sender id is fault");
			throw new Exception();
		}
	}

}
