package org.eclipse.dex.server.demo.smartcity.base.dto;

import java.util.Date;
import java.util.List;

import org.eclipse.dex.server.demo.utils.JsonFormatUtil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Es112MtmdaReceptVo {
	
	@JsonFormat(shape= JsonFormat.Shape.STRING, pattern= JsonFormatUtil.PATTERN3, timezone=JsonFormatUtil.TIMEZONE)
    private Date retYmdHms;
    private Integer retCnt;
    private List<Es112MtmdaReceptDto> retData;

	public Es112MtmdaReceptVo() {
	}

	public Es112MtmdaReceptVo(Date retYmdHms, Integer retCnt, List<Es112MtmdaReceptDto> retData) {
		this.retYmdHms = retYmdHms;
		this.retCnt = retCnt;
		this.retData = retData;
	}

	public Date getRetYmdHms() {
		return retYmdHms;
	}

	public void setRetYmdHms(Date retYmdHms) {
		this.retYmdHms = retYmdHms;
	}

	public Integer getRetCnt() {
		return retCnt;
	}

	public void setRetCnt(Integer retCnt) {
		this.retCnt = retCnt;
	}

	public List<Es112MtmdaReceptDto> getRetData() {
		return retData;
	}

	public void setRetData(List<Es112MtmdaReceptDto> retData) {
		this.retData = retData;
	}

	public static class Es112MtmdaReceptDto {
//		private String retYmdHms; //시험기 측 문제 가능성 있음
        @JsonProperty("RECEPT_YMD")
		private String recept_ymd; //존재
        @JsonProperty("EVT_OCR_NO")
        private String evt_ocr_no; //존재
        @JsonProperty("MTMDA_PRCS_STATE")
        private String mtmda_prcs_state; // 문서와 다름 존재
//        private String prcs_state; 
        @JsonProperty("TITLE")
        private String title; //존재
        @JsonProperty("IMG_START_YMD_HMS")
        private String img_start_ymd_hms; //존재
        @JsonProperty("IMG_END_YMD_HMS")
        private String img_end_ymd_hms; //존재
        @JsonProperty("POINT_X")
        private Double point_x; //존재
        @JsonProperty("POINT_Y")
        private Double point_y; //존재
        @JsonProperty("ADRES_NM")
        private String adres_nm; //존재
        @JsonProperty("CONTS")
        private String conts; //존재
        @JsonProperty("RECEPT_NM")
        private String recept_nm; //존재
        @JsonProperty("RECEPT_TELNO")
        private String recept_telno; //존재
        private Integer imageSetCnt; // 존재
//        private String file_id;
        private List<Es112MtmdaReceptAtchDto> imageSet; //문서와 다름 존재
        
        
		public Es112MtmdaReceptDto() {
		}
		
		public Es112MtmdaReceptDto(/*String retYmdHms,*/ String recept_ymd, String evt_ocr_no, String mtmda_prcs_state,/*String prcs_state,*/ String title, String img_start_ymd_hms, String img_end_ymd_hms, 
				Double point_x, Double point_y, String adres_nm, String conts, String recept_nm, String recept_telno, Integer imageSetCnt, List<Es112MtmdaReceptAtchDto> imageSet/*, String file_id*/) {
//			this.retYmdHms = retYmdHms; 
			this.recept_ymd = recept_ymd;
			this.evt_ocr_no = evt_ocr_no;
			this.mtmda_prcs_state = mtmda_prcs_state;
//			this.prcs_state = prcs_state;
			this.title = title;
			this.img_start_ymd_hms = img_start_ymd_hms;
			this.img_end_ymd_hms = img_end_ymd_hms;
			this.point_x = point_x;
			this.point_y = point_y;
			this.adres_nm = adres_nm;
			this.conts = conts;
			this.recept_nm = recept_nm;
			this.recept_telno = recept_telno;
			this.imageSetCnt = imageSetCnt;
			this.imageSet = imageSet;
//			this.file_id = file_id;
		}

		
//		public String getRetYmdHms() {
//			return retYmdHms;
//		}
//
//		public void setRetYmdHms(String retYmdHms) {
//			this.retYmdHms = retYmdHms;
//		}
//
//		public String getRecept_ymd() {
//			return recept_ymd;
//		}
//
//		public void setRecept_ymd(String recept_ymd) {
//			this.recept_ymd = recept_ymd;
//		}
		
		
		public String getEvt_ocr_no() {
			return evt_ocr_no;
		}

		public void setEvt_ocr_no(String evt_ocr_no) {
			this.evt_ocr_no = evt_ocr_no;
		}

//		public String getPrcs_state() {
//			return prcs_state;
//		}
//
//		public void setPrcs_state(String prcs_state) {
//			this.prcs_state = prcs_state;
//		}

		public String getMtmda_prcs_state() {
			return mtmda_prcs_state;
		}

		public void setMtmda_prcs_state(String mtmda_prcs_state) {
			this.mtmda_prcs_state = mtmda_prcs_state;
		}

		public String getTitle() {
			return title;
		}

		public void setTitle(String title) {
			this.title = title;
		}

		public String getImg_start_ymd_hms() {
			return img_start_ymd_hms;
		}

		public void setImg_start_ymd_hms(String img_start_ymd_hms) {
			this.img_start_ymd_hms = img_start_ymd_hms;
		}

		public String getImg_end_ymd_hms() {
			return img_end_ymd_hms;
		}

		public void setImg_end_ymd_hms(String img_end_ymd_hms) {
			this.img_end_ymd_hms = img_end_ymd_hms;
		}

		public Double getPoint_x() {
			return point_x;
		}

		public void setPoint_x(Double point_x) {
			this.point_x = point_x;
		}

		public Double getPoint_y() {
			return point_y;
		}

		public void setPoint_y(Double point_y) {
			this.point_y = point_y;
		}

		public String getAdres_nm() {
			return adres_nm;
		}

		public void setAdres_nm(String adres_nm) {
			this.adres_nm = adres_nm;
		}

		public String getConts() {
			return conts;
		}

		public void setConts(String conts) {
			this.conts = conts;
		}

		public String getRecept_nm() {
			return recept_nm;
		}

		public void setRecept_nm(String recept_nm) {
			this.recept_nm = recept_nm;
		}

		public String getRecept_telno() {
			return recept_telno;
		}

		public void setRecept_telno(String recept_telno) {
			this.recept_telno = recept_telno;
		}

		public Integer getImageSetCnt() {
			return imageSetCnt;
		}
		public void setImageSetCnt(Integer imageSetCnt) {
			this.imageSetCnt = imageSetCnt;
		}
		public List<Es112MtmdaReceptAtchDto> getImageSet() {
			return imageSet;
		}
		public void setImageSet(List<Es112MtmdaReceptAtchDto> imageSet) {
			this.imageSet = imageSet;
		}

//		public String getFile_id() {
//			return file_id;
//		}
//
//		public void setFile_id(String file_id) {
//			this.file_id = file_id;
//		}
		
		       
    }

    public static class Es112MtmdaReceptAtchDto {
        private String file_id;
        private Character file_type;
        
		public Es112MtmdaReceptAtchDto() {
		}
		
		public Es112MtmdaReceptAtchDto(String file_id, Character file_type) {
			this.file_id = file_id;
			this.file_type = file_type;
		}
		public String getFile_id() {
			return file_id;
		}
		public void setFile_id(String file_id) {
			this.file_id = file_id;
		}
		public Character getFile_type() {
			return file_type;
		}
		public void setFile_type(Character file_type) {
			this.file_type = file_type;
		}
        
    }

}
