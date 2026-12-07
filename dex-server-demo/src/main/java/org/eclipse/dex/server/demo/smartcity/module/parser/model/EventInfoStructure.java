package org.eclipse.dex.server.demo.smartcity.module.parser.model;

public class EventInfoStructure {
	
	/**
	 * 이벤트서비스 등록시 자동으로 하위 항목들 추가되도록 구현한 전역변수
	 * 하위 항목들 변경시 수정 필요
	 */
	
	public static String[][] list119F = {
			{"긴급 출동 시퀀스 번호", "erId"},
			{"전문 구분 코드", "erStatusPrCd"},
			{"진행 구분 코드 (최신문서 상태)", "erStatusCd"},
			{"진행 구분 코드 (현재문서 상태)", "erStatusCdHistory"},
			{"진행 구분 일시", "erOcYmdhms"},
			{"송신번호", "erSndNo"},
			{"종 별명", "erTypeNm"},
			{"종별코드 세부분류명", "erTypeDetailNm"},
			{"발생위치 (위도)", "erLatitude"},
			{"발생위치 (경도)", "erLongitude"},
			{"발생위치명 (전체주소)", "erLoc"},
			{"법정동코드시도", "erLocCd"},
			{"로그인 일시", "erLoginYmdhms"},
			{"전송자 아이디", "erSndId"},
			{"긴급구조표준접수 번호", "erNo"},
			{"발생 일시", "erOcYmdhms"}
	};
	public static String[][] list112A = {
			{"접수 유형", "mtmdaPrcsTyCd"},
			{"처리상태", "mtmdaPrcsState"},
			{"수집일자", "receptPrcsYmdHms"},
			{"접수 아이디", "receptId"},
			{"접수 번호", "evtOcrNo"},
			{"접수 일자", "receptYmd"},
			{"제목", "title"},
			{"영상 시작 시각", "imgStartYmdHms"},
			{"영상 종료 시각", "imgEndYmdHms"},
			{"위도", "pointX"},
			{"경도", "pointY"},
			{"위치 주소", "adresNm"},
			{"내용", "conts"},
			{"수집완료 여부", "receptPrcsYn"},
			{"파일 ID 처리일자", "fileIdReturnYmdHms"},
			{"등록일자", "rgsDate"},
			{"접수담당자 이름", "receptNm"},
			{"접수담당자 연락처", "receptTelno"},
			{"사건접수 번호", "recvNo"},
			{"수정일시", "updDate"},
			{"이미지 정보", "imageSet"}
	};
	public static String[][] list112B = {
			{"긴급 영상 시퀀스 번호", "erId"},
			{"전문 구분 코드", "erStatusPrCd"},
			{"진행 구분 코드 (최신문서 상태)", "erStatusCd"},
			{"진행 구분 코드 (현재문서 상태)", "erStatusCdHistory"},
			{"사건번호", "erCaseNo"},
			{"사고등급", "erCaseClass"},
			{"사고유형", "erCaseType"},
			{"사고지점 위도", "erLatitude"},
			{"사고지점 경도", "erLongitude"},
			{"사고지점 주소", "erLoc"},
			{"지역코드", "erLocCd"},
			{"사건발생일시", "erOcYmdhms"},
			{"사용자 아이디", "erSndId"}
	};
	public static String[][] listDSC = {
			{"사회적 약자 시퀀스 번호", "mgId"},
			{"로그인 일시", "mgLoginYmdhms"},
			{"발생번호", "mgOcId"},
			{"발생일시", "mgOcYmdhms"},
			{"서비스 유형", "mgStype"},
			{"사건지점 위도", "mgLatitude"},
			{"사건지점 경도", "mgLongitude"},
			{"사건지점 주소", "mgLoc"},
			{"지역코드", "mgLocCd"},
			{"REF ID", "mgRefId"},
			{"약자 이름", "mgName"},
			{"약자 핸드폰", "mgPhone"},
			{"약자 출생일", "mgBirth"},
			{"약자 성별", "mgGender"},
			{"약자 주소(주거지)", "mgAddress"},
			{"보호자 이름", "mgGname"},
			{"보호자 핸드폰", "mgGphone"},
			{"이미지", "mgImg"},
			{"신상정보", "mgPinfo"},
			{"특이사항", "mgEtc"},
			{"전송자 아이디", "mgSndId"}
	};
	public static String[][] listForest = {
			{"산불발생 연계정보 아이디", "lkInfoId"},
			{"산불발생 수신일자 시각", "rcvYmdHms"},
			{"산불발생 연번", "seqNo"},
			{"산불발생 진행상태", "tpStatus"},
			{"산불발생 접수일시분", "rcvYmdhm"},
			{"산불발생 위치", "loc"},
			{"산불발생 위도", "pointY"},
			{"산불발생 경도", "pointX"}
			
	};
	public static String[][] listEhr = {
			{"우량 연계정보 아이디", "lkInfoId"},
			{"우량 수신일자 시각", "rcvYmdHms"},
			{"우량 연번", "seqNo"},
			{"우량 관측소 코드", "obsvtId"},
			{"우량 관측 일시분", "obsvtYmdhm"},
			{"우량 관측소 명", "obsvtNm"},
			{"우량 단위 등급", "rfhrStatus"},
			{"우량 시강우", "hrrf"},
			{"우량 위도", "pointY"},
			{"우량 경도", "pointX"}
	};
	public static String[][] listEka = {
			{"고속도로 특별상황 연계정보 아이디", "lkInfoId"},
			{"고속도로 특별상황 수신일자 시각", "rcvYmdHms"},
			{"고속도로 특별상황 연번", "seqNo"},
			{"고속도로 특별상황 종료여부", "endYn"},
			{"고속도로 특별상황 일시분", "ymdhm"},
			{"고속도로 특별상황 위치", "loc"},
			{"고속도로 특별상황 상하행구분", "updn"},
			{"고속도로 특별상황 도로 아이디", "gId"},
			{"고속도로 특별상황 내용", "stat"},
			{"고속도로 특별상황 위도", "pointY"},
			{"고속도로 특별상황 경도", "pointX"}
			
	};
	public static String[][] listEka10 = {
			{"기상정보 AWS 아이디", "lkInfoId"},
			{"기상정보 수신일자 시각", "rcvYmdHms"},
			{"기상정보 연번", "seqNo"},
			{"기상정보 위치", "loc"},
			{"기상정보 관측 일시분", "obsvtYmdhm"},
			{"기상정보 관측소 주소", "obsvtAddr"},
			{"기상정보 위도", "pointY"},
			{"기상정보 경도", "pointX"},
			{"기상정보 기상상태 코드", "awsLvlTp"},
			{"기상정보 기상상태", "awsLvl"},
			{"기상상태 풍향", "wind"},
			{"기상정보 풍속", "ws"},
			{"기상상태 기온", "ta"},
			{"기상상태 일누적 강수량", "qtyDay"}
	};
	public static String[][] listEkds = {
			{"동네예보 연계정보 아이디", "lkInfoId"},
			{"동네예보 수신일자시각", "rcvYmdHms"},
			{"동네예보 연번", "seqNo"},
			{"동네예보 발표일시분", "fcYmdhm"},
			{"동네예보 위치", "loc"},
			{"동네예보 위도", "pointY"},
			{"동네예보 경도", "pointX"},
			{"강수확률 1", "rain1"},
			{"강수확률 2", "rain2"},
			{"강수확률 3", "rain3"},
			{"강수확률 4", "rain4"},
			{"강수확률 5", "rain5"},
			{"온도 1", "tem1"},
			{"온도 2", "tem2"},
			{"온도 3", "tem3"},
			{"온도 4", "tem4"},
			{"온도 5", "tem5"},
			{"습도 1", "hum1"},
			{"습도 2", "hum2"},
			{"습도 3", "hum3"},
			{"습도 4", "hum4"},
			{"습도 5", "hum5"},
			{"날씨 1", "wad1"},
			{"날씨 2", "wad2"},
			{"날씨 3", "wad3"},
			{"날씨 4", "wad4"},
			{"날씨 5", "wad5"}
	};
	public static String[][] listEarth = {
			{"지진 연계정보 아이디", "lkInfoId"},
			{"지진 수신일자 시각", "rcvYmdHms"},
			{"지진 연번", "seqNo"},
			{"지진 발생시분초", "ocrYmdhms"},
			{"지진 발생 위치", "loc"},
			{"지진 발생 위도", "pointY"},
			{"지진 발생 경도", "pointX"},
			{"지진 규모(리히터)", "earthInfmScle"},
			{"지진 등급", "earthInfmNoOrd"},
			{"지진 참고번호", "earthInfmNoRef"},
			{"지진 지점번호", "earthInfmCdStn"}
	};
	public static String[][] listEne = {
			{"응급 복구 장비 연계정보 아이디", "lkInfoId"},
			{"응급 복구 장비 수신일자 시각", "rcvYmdHms"},
			{"응급 복구 장비 연번", "seqNo"},
			{"응급 복구 장비 장비연번", "aseqNo"},
			{"응급 복구 장비 장비코드", "equpCd"},
			{"응급 복구 장비 장비명", "equpName"},
			{"응급 복구 장비 수량", "amt"},
			{"응급 복구 장비 지역코드", "areaCd"},
			{"응급 복구 장비 지역코드(행정동)", "areaCdH"},
			{"응급 복구 장비 지역명", "areaName"},
			{"응급 복구 장비 소유사", "company"},
			{"응급 복구 장비 소유자", "ownerName"},
			{"응급 복구 장비 위도", "pointY"},
			{"응급 복구 장비 경도", "pointX"}
	};
	public static String[][] listInform = {
			{"기상특보 연계정보 아이디", "lkInfoId"},
			{"기상특보 수신일자 시각", "rcvYmdHms"},
			{"기상특보 연번", "seqNo"},
			{"kma 발표 일시분초", "kmaYmdhms"},
			{"kma 발표 연번", "kmaSeqNo"},
			{"kma 발표 제목", "kmaTitle"},
			{"kma 발표 내용", "kmaStatCtnt"},
			{"kma 발표 지역", "kmaStatArea"},
			{"kma 예비특보", "kmaPwVl"},
			{"kma 지점번호", "kmaCdStn"}
	};
	public static String[][] listEnf = {
			{"소방서 연계정보 아이디", "lkInfoId"},
			{"소방서 수신일자 시각", "rcvYmdHms"},
			{"소방서 연번", "seqNo"},
			{"소방서 아이디", "firsId"},
			{"소방서 명", "firsNm"},
			{"소방서 지역코드", "areaCd"},
			{"소방서 지역주소", "areaAddr"},
			{"소방서 cdGis 코드", "cdGis"},
			{"소방서 전화번호", "tel"},
			{"소방서 팩스번호", "fax"}
	};
	public static String[][] listEro = {
			{"시가지 도로 돌발상황 연계정보 아이디", "lkInfoId"},
			{"시가지 도로 돌발상황 수신일자 시각", "rcvYmdHms"},
			{"시가지 도로 돌발상황 연번", "seqNo"},
			{"시가지 도로 돌발상황 표준링크 아이디", "stdLinkId"},
			{"시가지 도로 돌발상황 노선명", "roadName"},
			{"시가지 도로 돌발상황 발생일시", "measureTime"},
			{"시가지 도로 돌발상황 등록일시", "rgsDate"},
			{"시가지 도로 돌발상황 상황내용", "typeOther"}
	};
	public static Object[][] listDUC = {
			{"산불발생정보",  "forest", listForest},
			{"우량단위", "ehr", listEhr},
			{"고속도로 특별상황 관리", "eka", listEka},
			{"기상정보 AWS", "eka10", listEka10},
			{"동네예보", "ekds", listEkds},
			{"지진현황", "earth", listEarth},
			{"응급 복구 장비", "ene", listEne},
			{"기상특보", "inform", listInform},
			{"소방서", "enf", listEnf},
			{"시가지 도로 돌발상황 정보", "ero", listEro}
	};
	
	public static String[][] listSample1 = {
			{"샘플1_시가지", "lkInfoId"},
			{"샘플1_전번", "lkInfoId2"},
	};
	public static String[][] listSample2 = {
			{"샘플2_시가지", "lkInfoId_1"},
			{"샘플2_전번", "lkInfoId_2"},
	};
	public static Object[][] listSample = {
			{"샘플1", "sample1", listSample1},
			{"샘플2", "sample2", listSample2}
	};
	
}
