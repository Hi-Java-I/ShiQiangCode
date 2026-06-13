/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo.certification;

/**
 * 医生签名证书凭证ID申请请求参数
 * @author Ldl 
 * @since 1.0.0
 */
public class CertificateApplyParamVO {

    private String idNo;// 证书申请人身份证号
    private String name;// 证书申请人真实姓名
    private String phoneNo;// 证书申请人当前使用手机号
    private String photoFront;// 身份证正面图片数据(base64)
    private String photoBack;// 身份证背面图片数据(base64)
    private String bankNo;// 银行卡号
    private String bankPhoneNo;// 银行卡绑定的手机号

    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getPhotoFront() {
        return photoFront;
    }

    public void setPhotoFront(String photoFront) {
        this.photoFront = photoFront;
    }

    public String getPhotoBack() {
        return photoBack;
    }

    public void setPhotoBack(String photoBack) {
        this.photoBack = photoBack;
    }

    public String getBankNo() {
        return bankNo;
    }

    public void setBankNo(String bankNo) {
        this.bankNo = bankNo;
    }

    public String getBankPhoneNo() {
        return bankPhoneNo;
    }

    public void setBankPhoneNo(String bankPhoneNo) {
        this.bankPhoneNo = bankPhoneNo;
    }

    @Override
    public String toString() {
        return "CertificateApplyParamVO [idNo=" + idNo + ", name=" + name + ", phoneNo=" + phoneNo + ", photoFront=" + photoFront + ", photoBack="
                + photoBack + ", bankNo=" + bankNo + ", bankPhoneNo=" + bankPhoneNo + "]";
    }


}
