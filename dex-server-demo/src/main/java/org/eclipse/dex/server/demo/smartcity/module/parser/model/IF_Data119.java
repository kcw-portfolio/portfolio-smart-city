package org.eclipse.dex.server.demo.smartcity.module.parser.model;

public class IF_Data119 {
	// 파싱 성공 - true 실패 - false
	Boolean isSuccess;
	// 송신번호, 발생번호 - 유일한 번호 Key 로 활용
	String sendingNumber;
	// 종별명 - 로그인시 공백값 처리
	String type;
	// 종별세부명 - 로그인시 공백값 처리
	String detailType;
	// 발생위치(경도) - 로그인시 공백값 처리
	String eventLongitude;
	// 발생위치(위도) - 로그인시 공백값 처리
	String eventLatitude;
	// 발생위치명(전체주소) - 로그인시 공백값 처리
	String locationName;
	// 법정동코드시도 - 필수
	String bjdCodeSiDo;
	// 로그인일시, 발생일시 - 필수
	String dLoginDate;
	// 전송자아이디 - 필수
	String userID;

	public Boolean getIsSuccess() {
		return isSuccess;
	}

	public void setIsSuccess(Boolean isSuccess) {
		this.isSuccess = isSuccess;
	}

	public String getSendingNumber() {
		return sendingNumber;
	}

	public void setSendingNumber(String sendingNumber) {
		this.sendingNumber = sendingNumber;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getDetailType() {
		return detailType;
	}

	public void setDetailType(String detailType) {
		this.detailType = detailType;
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

	public String getLocationName() {
		return locationName;
	}

	public void setLocationName(String locationName) {
		this.locationName = locationName;
	}

	public String getBjdCodeSiDo() {
		return bjdCodeSiDo;
	}

	public void setBjdCodeSiDo(String bjdCodeSiDo) {
		this.bjdCodeSiDo = bjdCodeSiDo;
	}

	public String getdLoginDate() {
		return dLoginDate;
	}

	public void setdLoginDate(String dLoginDate) {
		this.dLoginDate = dLoginDate;
	}

	public String getUserID() {
		return userID;
	}

	public void setUserID(String userID) {
		this.userID = userID;
	}

	@Override
	public String toString() {
		return "IF_Data119 [isSuccess=" + isSuccess + ", sendingNumber=" + sendingNumber + ", type=" + type
				+ ", detailType=" + detailType + ", eventLongitude=" + eventLongitude + ", eventLatitude="
				+ eventLatitude + ", locationName=" + locationName + ", bjdCodeSiDo=" + bjdCodeSiDo + ", dLoginDate="
				+ dLoginDate + ", userID=" + userID + "]";
	}

}
