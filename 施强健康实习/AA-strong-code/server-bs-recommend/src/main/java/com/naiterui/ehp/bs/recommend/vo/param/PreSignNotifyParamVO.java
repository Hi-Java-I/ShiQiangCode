/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.param;

import java.util.List;



/**
 * 药方签名回调参数
 * @author Ldl 
 * @since 1.0.0
 */
public class PreSignNotifyParamVO {

    private String signTitle;// 签署标题
    private String signSerial;// 签署单号
    private String phoneNo;// 用户手机号
    private String signedStatus;// 签署状态 1:已签署
    private List<SignedFile> signedFiles;// 已签署文件数组

    public class SignedFile {
        private String fileName;// 文件名 带文件后缀
        private String uuId;// 签署任务的唯一标识
        private String fileiId;// 已签署文件id

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getUuId() {
            return uuId;
        }

        public void setUuId(String uuId) {
            this.uuId = uuId;
        }

        public String getFileiId() {
            return fileiId;
        }

        public void setFileiId(String fileiId) {
            this.fileiId = fileiId;
        }


        @Override
        public String toString() {
            return "SignedFile [fileName=" + fileName + ", uuId=" + uuId + ", fileiId=" + fileiId + "]";
        }
    }


    public String getSignTitle() {
        return signTitle;
    }

    public void setSignTitle(String signTitle) {
        this.signTitle = signTitle;
    }

    public String getSignSerial() {
        return signSerial;
    }

    public void setSignSerial(String signSerial) {
        this.signSerial = signSerial;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getSignedStatus() {
        return signedStatus;
    }

    public void setSignedStatus(String signedStatus) {
        this.signedStatus = signedStatus;
    }

    public List<SignedFile> getSignedFiles() {
        return signedFiles;
    }

    public void setSignedFiles(List<SignedFile> signedFiles) {
        this.signedFiles = signedFiles;
    }


    @Override
    public String toString() {
        return "CertificationNotifyParamVO [signTitle=" + signTitle + ", signSerial=" + signSerial + ", phoneNo=" + phoneNo + ", signedStatus="
                + signedStatus + ", signedFiles=" + signedFiles + "]";
    }

}
