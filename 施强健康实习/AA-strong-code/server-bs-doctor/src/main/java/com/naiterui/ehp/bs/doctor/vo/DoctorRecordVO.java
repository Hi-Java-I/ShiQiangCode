package com.naiterui.ehp.bs.doctor.vo;

public class DoctorRecordVO {

    private String certNo;// 身份证号
    private String phone;// 医生手机号
    private String doctorName;// 医生姓名
    private Long doctorId;// 医生ID
    private Long ucUserId = 0L;//用户中心Id

    public Long getUcUserId() {
        return ucUserId;
    }

    public void setUcUserId(Long ucUserId) {
        this.ucUserId = ucUserId;
    }

    public String getCertNo() {
        return certNo;
    }

    public void setCertNo(String certNo) {
        this.certNo = certNo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    @Override
    public String toString() {
        return "DoctorRecordDTO [certNo=" + certNo + ", phone=" + phone + ", doctorName=" + doctorName + ", doctorId=" + doctorId + "]";
    }
}
