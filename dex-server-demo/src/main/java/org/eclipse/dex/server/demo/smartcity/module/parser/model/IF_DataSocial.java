package org.eclipse.dex.server.demo.smartcity.module.parser.model;

public class IF_DataSocial {
	// 파싱 성공 - true 실패 - false
	Boolean isSuccess;
	// 사건번호 - 필수, 유일한번호 Key 로 활용
	String eventNumber;
	// 서비스유형 - 필수
	String serviceType;
	// 사건지점위치(경도) - 필수
	String eventLongitude;
	// 사건지점위치(위도) - 필수
	String eventLatitude;
	// 사건지점전체주소 - 필수
	String eventAddress;
	// 지역코드 - 필수
	String areaCode;
	// Ref_ID
	String refID;
	// 이름 - 필수
	String wName;
	// 핸드폰번호 - 필수
	String wPhoneNum;
	// 출생일
	String wBirthDate;
	// 성별
	String wGender;
	// 주소(주거지)
	String wAddress;
	// 보호자 이름
	String gName;
	// 보호자 핸드폰
	String gPhoneNum;
	// 발생일시
	String eventOccurDate;
	// 이미지
	String image;
	// 신상정보
	String wInformation;
	// 특이사항
	String note;
	// 전송자아이디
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

	public String getServiceType() {
		return serviceType;
	}

	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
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

	public String getRefID() {
		return refID;
	}

	public void setRefID(String refID) {
		this.refID = refID;
	}

	public String getwName() {
		return wName;
	}

	public void setwName(String wName) {
		this.wName = wName;
	}

	public String getwPhoneNum() {
		return wPhoneNum;
	}

	public void setwPhoneNum(String wPhoneNum) {
		this.wPhoneNum = wPhoneNum;
	}

	public String getwBirthDate() {
		return wBirthDate;
	}

	public void setwBirthDate(String wBirthDate) {
		this.wBirthDate = wBirthDate;
	}

	public String getwGender() {
		return wGender;
	}

	public void setwGender(String wGender) {
		this.wGender = wGender;
	}

	public String getwAddress() {
		return wAddress;
	}

	public void setwAddress(String wAddress) {
		this.wAddress = wAddress;
	}

	public String getgName() {
		return gName;
	}

	public void setgName(String gName) {
		this.gName = gName;
	}

	public String getgPhoneNum() {
		return gPhoneNum;
	}

	public void setgPhoneNum(String gPhoneNum) {
		this.gPhoneNum = gPhoneNum;
	}

	public String getEventOccurDate() {
		return eventOccurDate;
	}

	public void setEventOccurDate(String eventOccurDate) {
		this.eventOccurDate = eventOccurDate;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public String getwInformation() {
		return wInformation;
	}

	public void setwInformation(String wInformation) {
		this.wInformation = wInformation;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getUserID() {
		return userID;
	}

	public void setUserID(String userID) {
		this.userID = userID;
	}

	@Override
	public String toString() {
		return "IF_DataSocial [isSuccess=" + isSuccess + ", eventNumber=" + eventNumber + ", serviceType=" + serviceType
				+ ", eventLongitude=" + eventLongitude + ", eventLatitude=" + eventLatitude + ", eventAddress="
				+ eventAddress + ", areaCode=" + areaCode + ", refID=" + refID + ", wName=" + wName + ", wPhoneNum="
				+ wPhoneNum + ", wBirthDate=" + wBirthDate + ", wGender=" + wGender + ", wAddress=" + wAddress
				+ ", gName=" + gName + ", gPhoneNum=" + gPhoneNum + ", eventOccurDate=" + eventOccurDate + ", image="
				+ image + ", wInformation=" + wInformation + ", note=" + note + ", userID=" + userID + "]";
	}

}
