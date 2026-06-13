/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.prescription.sign;



/**
 * 药方签名VO
 * @author Ldl 
 * @since 1.0.0
 */
public class PrescriptionSignVO {

    private String doctorName;// 医生名称: like 医生:王建国
    private String hospitalName;// 所属医院名称
    private String signTime;// 签名时间 2017.08.01 17:55:30

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getSignTime() {
        return signTime;
    }

    public void setSignTime(String signTime) {
        this.signTime = signTime;
    }


    @Override
    public String toString() {
        return "PrescriptionSignVO [doctorName=" + doctorName + ", hospitalName=" + hospitalName + ", signTime=" + signTime + "]";
    }

}
