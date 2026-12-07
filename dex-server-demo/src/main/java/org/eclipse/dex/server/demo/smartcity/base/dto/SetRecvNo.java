package org.eclipse.dex.server.demo.smartcity.base.dto;

public class SetRecvNo {
	
    private String creNo;
    private String recvNo;
    private String recvYmdHms;
    
    public static class SetRecvNoDto{
    	
        private Character rMsg;
              
		public SetRecvNoDto() {
		}

		public SetRecvNoDto(Character rMsg) {
			this.rMsg = rMsg;
		}

		public Character getrMsg() {
			return rMsg;
		}

		public void setrMsg(Character rMsg) {
			this.rMsg = rMsg;
		}

		public String toString(String callback) {
			// TODO Auto-generated method stub
			return callback + "(rMsg=" + rMsg + ")";
		}
		
		
    }
    
	public SetRecvNo() {
	}

	public SetRecvNo(String creNo, String recvNo, String recvYmdHms) {
		this.creNo = creNo;
		this.recvNo = recvNo;
		this.recvYmdHms = recvYmdHms;
	}

	public String getCreNo() {
		return creNo;
	}

	public void setCreNo(String creNo) {
		this.creNo = creNo;
	}	

	public String getRecvNo() {
		return recvNo;
	}

	public void setRecvNo(String recvNo) {
		this.recvNo = recvNo;
	}

	public String getRecvYmdHms() {
		return recvYmdHms;
	}

	public void setRecvYmdHms(String recvYmdHms) {
		this.recvYmdHms = recvYmdHms;
	}
    
    

}
