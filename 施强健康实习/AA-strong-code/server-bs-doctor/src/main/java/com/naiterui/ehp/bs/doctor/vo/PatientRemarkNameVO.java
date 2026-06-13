package com.naiterui.ehp.bs.doctor.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientRemarkNameVO {

    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;
    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 备注名
     */
    private String remarkName;
    /**
     * 性别  0女 1男 2未知
     */
    private Integer gender;
    /**
     * 年龄
     */
    private Integer age;

    /** 手机 */
    private String phone;

    /** 地址 */
    private String address;
}
