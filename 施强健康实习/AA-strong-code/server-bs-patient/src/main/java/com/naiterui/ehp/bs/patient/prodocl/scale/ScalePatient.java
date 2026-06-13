package com.naiterui.ehp.bs.patient.prodocl.scale;

import java.util.Date;

/**
 * 量表填写患者信息
 * @author wangchuan
 * @since V2.19.0
 */
public class ScalePatient {
    /** 患者姓名 */
    private String patientName;

    /** 患者性别：0.女 1.男 */
    private Integer gender;

    /** 患者出生年月 */
    private Date birthday;

    /** 手机号 */
    private String phone;

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
