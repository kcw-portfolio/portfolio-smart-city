package org.eclipse.dex.server.demo.smartcity.module.parser.model;

public class IF_Head {
	// 파싱 성공 - true 실패 - false
	Boolean isSuccess;
	// 전문구분코드
	String eDocCode;
	// 진행구분코드
	String processCode;
	// 로그인일시, 진행구분일시
	String hLoginDate;
	// 송신시스템코드
	String transmissionSystemCode;
	// 수신시스템코드
	String receiveSystemCode;
	// 발송일시
	String sendDate;
	// Data 길이
	String dataLength;
	// 오류 내용 - 임시저장
	String errorMsg;
	// 어류 내용 - 영어
	String errorMsgEng;

	public Boolean getIsSuccess() {
		return isSuccess;
	}

	public void setIsSuccess(Boolean isSuccess) {
		this.isSuccess = isSuccess;
	}

	public String geteDocCode() {
		return eDocCode;
	}

	public void seteDocCode(String eDocCode) {
		this.eDocCode = eDocCode;
	}

	public String getProcessCode() {
		return processCode;
	}

	public void setProcessCode(String processCode) {
		this.processCode = processCode;
	}

	public String gethLoginDate() {
		return hLoginDate;
	}

	public void sethLoginDate(String hLoginDate) {
		this.hLoginDate = hLoginDate;
	}

	public String getTransmissionSystemCode() {
		return transmissionSystemCode;
	}

	public void setTransmissionSystemCode(String transmissionSystemCode) {
		this.transmissionSystemCode = transmissionSystemCode;
	}

	public String getReceiveSystemCode() {
		return receiveSystemCode;
	}

	public void setReceiveSystemCode(String receiveSystemCode) {
		this.receiveSystemCode = receiveSystemCode;
	}

	public String getSendDate() {
		return sendDate;
	}

	public void setSendDate(String sendDate) {
		this.sendDate = sendDate;
	}

	public String getDataLength() {
		return dataLength;
	}

	public void setDataLength(String dataLength) {
		this.dataLength = dataLength;
	}

	public String getErrorMsg() {
		return errorMsg;
	}

	public void setErrorMsg(String errorMsg) {
		this.errorMsg = errorMsg;
	}

	public String getErrorMsgEng() {
		return errorMsgEng;
	}

	public void setErrorMsgEng(String errorMsgEng) {
		this.errorMsgEng = errorMsgEng;
	}

	@Override
	public String toString() {
		return "IF_Head [isSuccess=" + isSuccess + ", eDocCode=" + eDocCode + ", processCode=" + processCode
				+ ", hLoginDate=" + hLoginDate + ", transmissionSystemCode=" + transmissionSystemCode
				+ ", receiveSystemCode=" + receiveSystemCode + ", sendDate=" + sendDate + ", dataLength=" + dataLength
				+ ", errorMsg=" + errorMsg + ", errorMsgEng=" + errorMsgEng + "]";
	}

}