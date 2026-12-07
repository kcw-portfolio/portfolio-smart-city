package org.eclipse.dex.server.demo.smartcity.base.dto;

public class SetReceptPrcsOk {
	
    private String uid;
    private String retYmdHms;
    
	public SetReceptPrcsOk() {
	}
	
	public SetReceptPrcsOk(String uid, String retYmdHms) {
		this.uid = uid;
		this.retYmdHms = retYmdHms;
	}

	public String getUid() {
		return uid;
	}



	public void setUid(String uid) {
		this.uid = uid;
	}



	public String getRetYmdHms() {
		return retYmdHms;
	}



	public void setRetYmdHms(String retYmdHms) {
		this.retYmdHms = retYmdHms;
	}

	public static class SetReceptPrcsOkDto {
		
	    private String retCode;
	    private String retMsg;

		public SetReceptPrcsOkDto() {
		}

		public SetReceptPrcsOkDto(String retCode, String retMsg) {
			this.retCode = retCode;
			this.retMsg = retMsg;
		}

		public String getRetCode() {
			return retCode;
		}

		public void setRetCode(String retCode) {
			this.retCode = retCode;
		}

		public String getRetMsg() {
			return retMsg;
		}

		public void setRetMsg(String retMsg) {
			this.retMsg = retMsg;
		}

	}

}
