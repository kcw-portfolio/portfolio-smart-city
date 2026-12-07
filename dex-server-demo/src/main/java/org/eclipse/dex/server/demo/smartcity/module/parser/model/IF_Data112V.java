package org.eclipse.dex.server.demo.smartcity.module.parser.model;

public class IF_Data112V {
	// 파싱 성공 - true 실패 - false
	Boolean isSuccess;
	// 사건번호 - 필수, 유일한번호 Key 로 활용
	String eventNumber;
	// 사고등급 - 필수
	String eventGrade;
	// 사고유형 - 필수
	String eventType;
	// 사건번호 - 필수, 유일한번호 Key 로 활용
	String eventNumber2;
	// 사고지점위치(경도) - 필수
	String eventLongitude;
	// 사고지점위치(위도) - 필수
	String eventLatitude;
	// 사고지점전체주소 - 필수
	String eventAddress;
	// 지역코드 - PNU 코드
	String areaCode;
	// 사건발생일시 - 필수
	String eventOccurDate;
	// 경찰 시스템 ID - 필수
	String userID;

	public Boolean getIsSuccess() {
		return isSuccess;
	}

	public void setIsSuccess(Boolean isSuccess) {
		this.isSuccess = isSuccess;
	}

	public String getEventNumber() {
		return eventNumber;
	}

	public void setEventNumber(String eventNumber) {
		this.eventNumber = eventNumber;
	}

	public String getEventGrade() {
		return eventGrade;
	}

	public void setEventGrade(String eventGrade) {
		this.eventGrade = eventGrade;
	}

	public String getEventType() {
		return eventType;
	}

	public void setEventType(String eventType) {
		this.eventType = eventType;
	}

	public String getEventNumber2() {
		return eventNumber2;
	}

	public void setEventNumber2(String eventNumber2) {
		this.eventNumber2 = eventNumber2;
	}

	public String getEventLongitude() {
		return eventLongitude;
	}

	public void setEventLongitude(String eventLongitude) {
		this.eventLongitude = eventLongitude;
	}

	public String getEventLatitude() {
		return eventLatitude;
	}

	public void setEventLatitude(String eventLatitude) {
		this.eventLatitude = eventLatitude;
	}

	public String getEventAddress() {
		return eventAddress;
	}

	public void setEventAddress(String eventAddress) {
		this.eventAddress = eventAddress;
	}

	public String getAreaCode() {
		return areaCode;
	}

	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}

	public String getEventOccurDate() {
		return eventOccurDate;
	}

	public void setEventOccurDate(String eventOccurDate) {
		this.eventOccurDate = eventOccurDate;
	}

	public String getUserID() {
		return userID;
	}

	public void setUserID(String userID) {
		this.userID = userID;
	}

	@Override
	public String toString() {
		return "IF_Data112V [isSuccess=" + isSuccess + ", eventNumber=" + eventNumber + ", eventGrade=" + eventGrade
				+ ", eventType=" + eventType + ", eventNumber2=" + eventNumber2 + ", eventLongitude=" + eventLongitude
				+ ", eventLatitude=" + eventLatitude + ", eventAddress=" + eventAddress + ", areaCode=" + areaCode
				+ ", eventOccurDate=" + eventOccurDate + ", userID=" + userID + "]";
	}

}
