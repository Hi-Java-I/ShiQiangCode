/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.param;

import java.util.List;



/**
 * 药方预签署参数vo
 * @author Ldl 
 * @since 1.0.0
 */
public class PrescriptionPreSignParamVO {

    private String signTitle;// 签署标题
    private String certNo;// 身份证号
    private String phoneNo;// 用户手机号
    private String userName;// 用户名
    private String signatureAppearance;// 签名外观 base64编码值
    private String notifyUrl;// 文件签署后的签署结果通知地址
    private List<SignMaterials> imageFiles;// 签署图片文件对象数组 json

    public class SignMaterials {
        private String name;// 文件名 带文件后缀
        private String imageBase64Str;// 图片文件base64编码值

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getImageBase64Str() {
            return imageBase64Str;
        }

        public void setImageBase64Str(String imageBase64Str) {
            this.imageBase64Str = imageBase64Str;
        }


        @Override
        public String toString() {
            return "SignMaterials [name=" + name + ", imageBase64Str=" + imageBase64Str + "]";
        }

    }

    public String getSignTitle() {
        return signTitle;
    }

    public void setSignTitle(String signTitle) {
        this.signTitle = signTitle;
    }

    public String getCertNo() {
        return certNo;
    }

    public void setCertNo(String certNo) {
        this.certNo = certNo;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getSignatureAppearance() {
        return signatureAppearance;
    }

    public void setSignatureAppearance(String signatureAppearance) {
        this.signatureAppearance = signatureAppearance;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public List<SignMaterials> getImageFiles() {
        return imageFiles;
    }

    public void setImageFiles(List<SignMaterials> imageFiles) {
        this.imageFiles = imageFiles;
    }


    @Override
    public String toString() {
        return "PrescriptionPreSignParamVO [signTitle=" + signTitle + ", certNo=" + certNo + ", phoneNo=" + phoneNo + ", userName=" + userName
                + ", signatureAppearance=" + signatureAppearance + ", notifyUrl=" + notifyUrl + ", imageFiles=" + imageFiles + "]";
    }

}
