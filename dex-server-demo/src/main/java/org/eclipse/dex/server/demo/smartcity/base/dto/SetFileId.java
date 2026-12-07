package org.eclipse.dex.server.demo.smartcity.base.dto;

public class SetFileId {
	
    private String fileNm;
    private String fileId;
    
    public static class SetFileIdDto {

        private Character rMsg;
             
       	public SetFileIdDto() {
		}

		public SetFileIdDto(Character rMsg) {
			this.rMsg = rMsg;
		}

		public Character getrMsg() {
			return rMsg;
		}

		public void setrMsg(Character rMsg) {
			this.rMsg = rMsg;
		}

		public String toString(String callback) {
			return callback + "(rMsg=" + rMsg + ")";
		}
		
        
    }
    
	public SetFileId() {
	}

	public SetFileId(String fileNm, String fileId) {
		this.fileNm = fileNm;
		this.fileId = fileId;
	}

	public String getFileNm() {
		return fileNm;
	}

	public void setFileNm(String fileNm) {
		this.fileNm = fileNm;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}	
	
    
}
