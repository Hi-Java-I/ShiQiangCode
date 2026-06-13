/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.prescription.sign;

import java.io.Serializable;
import java.util.List;



/**
 * 签署结果通知给CRMVO
 * @author Ldl
 * @since 1.0.0
 */
public class SignNotifyToCRMVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 788074113029002761L;

    private String signSerial;// 签署单号
    private Long recomId;// 推荐ID

    private List<SignedFile> signedFiles;// 已签署文件数组

    public class SignedFile implements Serializable {
        /**
         * 字段或域定义：<code>serialVersionUID</code>
         */
        private static final long serialVersionUID = 6933611876275263560L;

        private String fileName;// 文件名 带文件后缀
        private String uuid;// 签署任务的唯一标识
        private String fileid;// 已签署文件id

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getUuid() {
            return uuid;
        }

        public void setUuid(String uuid) {
            this.uuid = uuid;
        }

        public String getFileid() {
            return fileid;
        }

        public void setFileid(String fileid) {
            this.fileid = fileid;
        }


        @Override
        public String toString() {
            return "SignedFile [fileName=" + fileName + ", uuid=" + uuid + ", fileid=" + fileid + "]";
        }

    }

    public String getSignSerial() {
        return signSerial;
    }

    public void setSignSerial(String signSerial) {
        this.signSerial = signSerial;
    }

    public Long getRecomId() {
        return recomId;
    }

    public void setRecomId(Long recomId) {
        this.recomId = recomId;
    }

    public List<SignedFile> getSignedFiles() {
        return signedFiles;
    }

    public void setSignedFiles(List<SignedFile> signedFiles) {
        this.signedFiles = signedFiles;
    }


    @Override
    public String toString() {
        return "SignNotifyToCRMVO [signSerial=" + signSerial + ", recomId=" + recomId + ", signedFiles=" + signedFiles + "]";
    }

}
