package org.eclipse.dex.server.demo.smartcity.base.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtch;

public class Content {
	
	private Long erId;
	private Integer erStatusCd;
	private String erCaseNo;
	private String erCaseClass;
	private String erCaseType;
	private Double erLatitude;
	private Double erLongitude;
	private String erLoc;
	private String erLocCd;
	private String erOcYmdhms;
	private String erSndId;
	private String note;
	private Integer useClass;
	private Date inserted;
	private Long insertedId;
	private String insertedIp;
	private Date updated;
	private Long updatedId;
	private String updatedIp;
	private String erSndNo;
	private String erLoginYmdhms;
	private String erNo;
	private String erPrYmdhms_1;
	private String erPrYmdhms_2;
	private String erPrYmdhms_3;
	private String erPrYmdhms_4;
	private String erTypeNm;
	private String erTypeDetailNm;
    private Long mgId;
    private String mgLoginYmdhms;
    private String mgOcId;
    private String mgOcYmdhms;
    private String mgStype;
    private Double mgLatitude;
    private Double mgLongitude;
    private String mgLoc;
    private String mgLocCd;
    private String mgRefId;
    private String mgName;
    private String mgPhone;
    private String mgBirth;
    private String mgGender;
    private String mgAddress;
    private String mgGname;
    private String mgGphone;
    private String mgImg;
    private String mgPinfo;
    private String mgEtc;
    private String mgSndId;
	private Long receptId;
	private String evtOcrNo;
	private String receptYmd;
	private String mtmdaOrcsTyCd;
	private String mtmdaOrcsState;
	private String title;
	private String imgStartYmdHms;
	private String imgEndYmdHms;
	private Double pointX;
	private Double pointY;
	private String adresNm;
	private String conts;
	private Character receptPrcsYn;
	private String receptPrcsYmdHms;
	private String fileIdReturnYmdHms;
	private Date rgsDate;
	private String receptNm;
	private String receptTelno;
	private String recvNo;
	private Date updDate;
	private List<Es112MtmdaReceptAtch> imageSet = new ArrayList<Es112MtmdaReceptAtch>();
	
	public Content() {
		super();
	}

	public Content(Long erId, Integer erStatusCd, String erCaseNo, String erCaseClass, String erCaseType, Double erLatitude, Double erLongitude, String erLoc, String erLocCd, String erOcYmdhms, String erSndId, String note, Integer useClass, Date inserted, Long insertedId, String insertedIp, Date updated, Long updatedId, String updatedIp, String erSndNo, String erLoginYmdhms, String erNo, String erPrYmdhms_1, String erPrYmdhms_2, String erPrYmdhms_3, String erPrYmdhms_4, String erTypeNm,
			String erTypeDetailNm, Long mgId, String mgLoginYmdhms, String mgOcId, String mgOcYmdhms, String mgStype, Double mgLatitude, Double mgLongitude, String mgLoc, String mgLocCd, String mgRefId, String mgName, String mgPhone, String mgBirth, String mgGender, String mgAddress, String mgGname, String mgGphone, String mgImg, String mgPinfo, String mgEtc, String mgSndId, Long receptId, String evtOcrNo, String receptYmd, String mtmdaOrcsTyCd, String mtmdaOrcsState, String title,
			String imgStartYmdHms, String imgEndYmdHms, Double pointX, Double pointY, String adresNm, String conts, Character receptPrcsYn, String receptPrcsYmdHms, String fileIdReturnYmdHms, Date rgsDate, String receptNm, String receptTelno, String recvNo, Date updDate, List<Es112MtmdaReceptAtch> imageSet) {
		super();
		this.erId = erId;
		this.erStatusCd = erStatusCd;
		this.erCaseNo = erCaseNo;
		this.erCaseClass = erCaseClass;
		this.erCaseType = erCaseType;
		this.erLatitude = erLatitude;
		this.erLongitude = erLongitude;
		this.erLoc = erLoc;
		this.erLocCd = erLocCd;
		this.erOcYmdhms = erOcYmdhms;
		this.erSndId = erSndId;
		this.note = note;
		this.useClass = useClass;
		this.inserted = inserted;
		this.insertedId = insertedId;
		this.insertedIp = insertedIp;
		this.updated = updated;
		this.updatedId = updatedId;
		this.updatedIp = updatedIp;
		this.erSndNo = erSndNo;
		this.erLoginYmdhms = erLoginYmdhms;
		this.erNo = erNo;
		this.erPrYmdhms_1 = erPrYmdhms_1;
		this.erPrYmdhms_2 = erPrYmdhms_2;
		this.erPrYmdhms_3 = erPrYmdhms_3;
		this.erPrYmdhms_4 = erPrYmdhms_4;
		this.erTypeNm = erTypeNm;
		this.erTypeDetailNm = erTypeDetailNm;
		this.mgId = mgId;
		this.mgLoginYmdhms = mgLoginYmdhms;
		this.mgOcId = mgOcId;
		this.mgOcYmdhms = mgOcYmdhms;
		this.mgStype = mgStype;
		this.mgLatitude = mgLatitude;
		this.mgLongitude = mgLongitude;
		this.mgLoc = mgLoc;
		this.mgLocCd = mgLocCd;
		this.mgRefId = mgRefId;
		this.mgName = mgName;
		this.mgPhone = mgPhone;
		this.mgBirth = mgBirth;
		this.mgGender = mgGender;
		this.mgAddress = mgAddress;
		this.mgGname = mgGname;
		this.mgGphone = mgGphone;
		this.mgImg = mgImg;
		this.mgPinfo = mgPinfo;
		this.mgEtc = mgEtc;
		this.mgSndId = mgSndId;
		this.receptId = receptId;
		this.evtOcrNo = evtOcrNo;
		this.receptYmd = receptYmd;
		this.mtmdaOrcsTyCd = mtmdaOrcsTyCd;
		this.mtmdaOrcsState = mtmdaOrcsState;
		this.title = title;
		this.imgStartYmdHms = imgStartYmdHms;
		this.imgEndYmdHms = imgEndYmdHms;
		this.pointX = pointX;
		this.pointY = pointY;
		this.adresNm = adresNm;
		this.conts = conts;
		this.receptPrcsYn = receptPrcsYn;
		this.receptPrcsYmdHms = receptPrcsYmdHms;
		this.fileIdReturnYmdHms = fileIdReturnYmdHms;
		this.rgsDate = rgsDate;
		this.receptNm = receptNm;
		this.receptTelno = receptTelno;
		this.recvNo = recvNo;
		this.updDate = updDate;
		this.imageSet = imageSet;
	}



	public Long getErId() {
		return erId;
	}

	public void setErId(Long erId) {
		this.erId = erId;
	}

	public Integer getErStatusCd() {
		return erStatusCd;
	}

	public void setErStatusCd(Integer erStatusCd) {
		this.erStatusCd = erStatusCd;
	}

	public String getErCaseNo() {
		return erCaseNo;
	}

	public void setErCaseNo(String erCaseNo) {
		this.erCaseNo = erCaseNo;
	}

	public String getErCaseClass() {
		return erCaseClass;
	}

	public void setErCaseClass(String erCaseClass) {
		this.erCaseClass = erCaseClass;
	}

	public String getErCaseType() {
		return erCaseType;
	}

	public void setErCaseType(String erCaseType) {
		this.erCaseType = erCaseType;
	}

	public Double getErLatitude() {
		return erLatitude;
	}

	public void setErLatitude(Double erLatitude) {
		this.erLatitude = erLatitude;
	}

	public Double getErLongitude() {
		return erLongitude;
	}

	public void setErLongitude(Double erLongitude) {
		this.erLongitude = erLongitude;
	}

	public String getErLoc() {
		return erLoc;
	}

	public void setErLoc(String erLoc) {
		this.erLoc = erLoc;
	}

	public String getErLocCd() {
		return erLocCd;
	}

	public void setErLocCd(String erLocCd) {
		this.erLocCd = erLocCd;
	}

	public String getErOcYmdhms() {
		return erOcYmdhms;
	}

	public void setErOcYmdhms(String erOcYmdhms) {
		this.erOcYmdhms = erOcYmdhms;
	}

	public String getErSndId() {
		return erSndId;
	}

	public void setErSndId(String erSndId) {
		this.erSndId = erSndId;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Integer getUseClass() {
		return useClass;
	}

	public void setUseClass(Integer useClass) {
		this.useClass = useClass;
	}

	public Date getInserted() {
		return inserted;
	}

	public void setInserted(Date inserted) {
		this.inserted = inserted;
	}

	public Long getInsertedId() {
		return insertedId;
	}

	public void setInsertedId(Long insertedId) {
		this.insertedId = insertedId;
	}

	public String getInsertedIp() {
		return insertedIp;
	}

	public void setInsertedIp(String insertedIp) {
		this.insertedIp = insertedIp;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Long getUpdatedId() {
		return updatedId;
	}

	public void setUpdatedId(Long updatedId) {
		this.updatedId = updatedId;
	}

	public String getUpdatedIp() {
		return updatedIp;
	}

	public void setUpdatedIp(String updatedIp) {
		this.updatedIp = updatedIp;
	}

	public String getErSndNo() {
		return erSndNo;
	}

	public void setErSndNo(String erSndNo) {
		this.erSndNo = erSndNo;
	}

	public String getErLoginYmdhms() {
		return erLoginYmdhms;
	}

	public void setErLoginYmdhms(String erLoginYmdhms) {
		this.erLoginYmdhms = erLoginYmdhms;
	}

	public String getErNo() {
		return erNo;
	}

	public void setErNo(String erNo) {
		this.erNo = erNo;
	}

	public String getErPrYmdhms_1() {
		return erPrYmdhms_1;
	}

	public void setErPrYmdhms_1(String erPrYmdhms_1) {
		this.erPrYmdhms_1 = erPrYmdhms_1;
	}

	public String getErPrYmdhms_2() {
		return erPrYmdhms_2;
	}

	public void setErPrYmdhms_2(String erPrYmdhms_2) {
		this.erPrYmdhms_2 = erPrYmdhms_2;
	}

	public String getErPrYmdhms_3() {
		return erPrYmdhms_3;
	}

	public void setErPrYmdhms_3(String erPrYmdhms_3) {
		this.erPrYmdhms_3 = erPrYmdhms_3;
	}

	public String getErPrYmdhms_4() {
		return erPrYmdhms_4;
	}

	public void setErPrYmdhms_4(String erPrYmdhms_4) {
		this.erPrYmdhms_4 = erPrYmdhms_4;
	}

	public String getErTypeNm() {
		return erTypeNm;
	}

	public void setErTypeNm(String erTypeNm) {
		this.erTypeNm = erTypeNm;
	}

	public String getErTypeDetailNm() {
		return erTypeDetailNm;
	}

	public void setErTypeDetailNm(String erTypeDetailNm) {
		this.erTypeDetailNm = erTypeDetailNm;
	}

	public Long getMgId() {
		return mgId;
	}

	public void setMgId(Long mgId) {
		this.mgId = mgId;
	}

	public String getMgLoginYmdhms() {
		return mgLoginYmdhms;
	}

	public void setMgLoginYmdhms(String mgLoginYmdhms) {
		this.mgLoginYmdhms = mgLoginYmdhms;
	}

	public String getMgOcId() {
		return mgOcId;
	}

	public void setMgOcId(String mgOcId) {
		this.mgOcId = mgOcId;
	}

	public String getMgOcYmdhms() {
		return mgOcYmdhms;
	}

	public void setMgOcYmdhms(String mgOcYmdhms) {
		this.mgOcYmdhms = mgOcYmdhms;
	}

	public String getMgStype() {
		return mgStype;
	}

	public void setMgStype(String mgStype) {
		this.mgStype = mgStype;
	}

	public Double getMgLatitude() {
		return mgLatitude;
	}

	public void setMgLatitude(Double mgLatitude) {
		this.mgLatitude = mgLatitude;
	}

	public Double getMgLongitude() {
		return mgLongitude;
	}

	public void setMgLongitude(Double mgLongitude) {
		this.mgLongitude = mgLongitude;
	}

	public String getMgLoc() {
		return mgLoc;
	}

	public void setMgLoc(String mgLoc) {
		this.mgLoc = mgLoc;
	}

	public String getMgLocCd() {
		return mgLocCd;
	}

	public void setMgLocCd(String mgLocCd) {
		this.mgLocCd = mgLocCd;
	}

	public String getMgRefId() {
		return mgRefId;
	}

	public void setMgRefId(String mgRefId) {
		this.mgRefId = mgRefId;
	}

	public String getMgName() {
		return mgName;
	}

	public void setMgName(String mgName) {
		this.mgName = mgName;
	}

	public String getMgPhone() {
		return mgPhone;
	}

	public void setMgPhone(String mgPhone) {
		this.mgPhone = mgPhone;
	}

	public String getMgBirth() {
		return mgBirth;
	}

	public void setMgBirth(String mgBirth) {
		this.mgBirth = mgBirth;
	}

	public String getMgGender() {
		return mgGender;
	}

	public void setMgGender(String mgGender) {
		this.mgGender = mgGender;
	}

	public String getMgAddress() {
		return mgAddress;
	}

	public void setMgAddress(String mgAddress) {
		this.mgAddress = mgAddress;
	}

	public String getMgGname() {
		return mgGname;
	}

	public void setMgGname(String mgGname) {
		this.mgGname = mgGname;
	}

	public String getMgGphone() {
		return mgGphone;
	}

	public void setMgGphone(String mgGphone) {
		this.mgGphone = mgGphone;
	}

	public String getMgImg() {
		return mgImg;
	}

	public void setMgImg(String mgImg) {
		this.mgImg = mgImg;
	}

	public String getMgPinfo() {
		return mgPinfo;
	}

	public void setMgPinfo(String mgPinfo) {
		this.mgPinfo = mgPinfo;
	}

	public String getMgEtc() {
		return mgEtc;
	}

	public void setMgEtc(String mgEtc) {
		this.mgEtc = mgEtc;
	}

	public String getMgSndId() {
		return mgSndId;
	}

	public void setMgSndId(String mgSndId) {
		this.mgSndId = mgSndId;
	}

	public Long getReceptId() {
		return receptId;
	}

	public void setReceptId(Long receptId) {
		this.receptId = receptId;
	}

	public String getEvtOcrNo() {
		return evtOcrNo;
	}

	public void setEvtOcrNo(String evtOcrNo) {
		this.evtOcrNo = evtOcrNo;
	}

	public String getReceptYmd() {
		return receptYmd;
	}

	public void setReceptYmd(String receptYmd) {
		this.receptYmd = receptYmd;
	}

	public String getMtmdaOrcsTyCd() {
		return mtmdaOrcsTyCd;
	}

	public void setMtmdaOrcsTyCd(String mtmdaOrcsTyCd) {
		this.mtmdaOrcsTyCd = mtmdaOrcsTyCd;
	}

	public String getMtmdaOrcsState() {
		return mtmdaOrcsState;
	}

	public void setMtmdaOrcsState(String mtmdaOrcsState) {
		this.mtmdaOrcsState = mtmdaOrcsState;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getImgStartYmdHms() {
		return imgStartYmdHms;
	}

	public void setImgStartYmdHms(String imgStartYmdHms) {
		this.imgStartYmdHms = imgStartYmdHms;
	}

	public String getImgEndYmdHms() {
		return imgEndYmdHms;
	}

	public void setImgEndYmdHms(String imgEndYmdHms) {
		this.imgEndYmdHms = imgEndYmdHms;
	}

	public Double getPointX() {
		return pointX;
	}

	public void setPointX(Double pointX) {
		this.pointX = pointX;
	}

	public Double getPointY() {
		return pointY;
	}

	public void setPointY(Double pointY) {
		this.pointY = pointY;
	}

	public String getAdresNm() {
		return adresNm;
	}

	public void setAdresNm(String adresNm) {
		this.adresNm = adresNm;
	}

	public String getConts() {
		return conts;
	}

	public void setConts(String conts) {
		this.conts = conts;
	}

	public Character getReceptPrcsYn() {
		return receptPrcsYn;
	}

	public void setReceptPrcsYn(Character receptPrcsYn) {
		this.receptPrcsYn = receptPrcsYn;
	}

	public String getReceptPrcsYmdHms() {
		return receptPrcsYmdHms;
	}

	public void setReceptPrcsYmdHms(String receptPrcsYmdHms) {
		this.receptPrcsYmdHms = receptPrcsYmdHms;
	}

	public String getFileIdReturnYmdHms() {
		return fileIdReturnYmdHms;
	}

	public void setFileIdReturnYmdHms(String fileIdReturnYmdHms) {
		this.fileIdReturnYmdHms = fileIdReturnYmdHms;
	}

	public Date getRgsDate() {
		return rgsDate;
	}

	public void setRgsDate(Date rgsDate) {
		this.rgsDate = rgsDate;
	}

	public String getReceptNm() {
		return receptNm;
	}

	public void setReceptNm(String receptNm) {
		this.receptNm = receptNm;
	}

	public String getReceptTelno() {
		return receptTelno;
	}

	public void setReceptTelno(String receptTelno) {
		this.receptTelno = receptTelno;
	}

	public String getRecvNo() {
		return recvNo;
	}

	public void setRecvNo(String recvNo) {
		this.recvNo = recvNo;
	}

	public Date getUpdDate() {
		return updDate;
	}

	public void setUpdDate(Date updDate) {
		this.updDate = updDate;
	}

	public List<Es112MtmdaReceptAtch> getImageSet() {
		return imageSet;
	}

	public void setImageSet(List<Es112MtmdaReceptAtch> imageSet) {
		this.imageSet = imageSet;
	}
	
	
}
