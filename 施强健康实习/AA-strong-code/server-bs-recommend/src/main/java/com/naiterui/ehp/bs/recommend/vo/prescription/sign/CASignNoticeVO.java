/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo.prescription.sign;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author Ldl
 * @param <T>
 * @since 1.0.0
 */
public class CASignNoticeVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6697492141749002026L;
    @JsonProperty("app_id")
    private String appId;//
    private String phoneNo;
    private String signInfo;
    private String signSerial;
    private String signTitle;
    private String signedStatus;
    @JsonIgnore(value = true)
    private List<SignedFile> signedFiles;

    public static class SignedFile implements Serializable {
        /**
         * 字段或域定义：<code>serialVersionUID</code>
         */
        private static final long serialVersionUID = 1262112868952457696L;
        private String fileName;
        private String fileid;
        private String uuid;

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getFileid() {
            return fileid;
        }

        public void setFileid(String fileid) {
            this.fileid = fileid;
        }

        public String getUuid() {
            return uuid;
        }

        public void setUuid(String uuid) {
            this.uuid = uuid;
        }


        @Override
        public String toString() {
            return "SignedFile [fileName=" + fileName + ", fileid=" + fileid + ", uuid=" + uuid + "]";
        }

    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getSignInfo() {
        return signInfo;
    }

    public void setSignInfo(String signInfo) {
        this.signInfo = signInfo;
    }

    public String getSignSerial() {
        return signSerial;
    }

    public void setSignSerial(String signSerial) {
        this.signSerial = signSerial;
    }

    public String getSignTitle() {
        return signTitle;
    }

    public void setSignTitle(String signTitle) {
        this.signTitle = signTitle;
    }

    public List<SignedFile> getSignedFiles() {
        return signedFiles;
    }

    public void setSignedFiles(List<SignedFile> signedFiles) {
        this.signedFiles = signedFiles;
    }

    public String getSignedStatus() {
        return signedStatus;
    }

    public void setSignedStatus(String signedStatus) {
        this.signedStatus = signedStatus;
    }


    @Override
    public String toString() {
        return "CASignNoticeVO [appId=" + appId + ", phoneNo=" + phoneNo + ", signInfo=" + signInfo + ", signSerial=" + signSerial + ", signTitle="
                + signTitle + ", signedStatus=" + signedStatus + ", signedFiles=" + signedFiles + "]";
    }

}
