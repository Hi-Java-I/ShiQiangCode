package com.drstrong.health.user.dto;

import lombok.Data;

import java.util.Date;


@Data
public class PatientPersonalDoctorDTO {
    /**
     * 患者id
     */
    private String id;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 关系创建时间
     */
    private Date createAt;

    /**
     * 来源(0:公众号,1:互联网医院,2:推荐咨询活动,3:患者找医生,4:场景二维码)
     */
    private Integer source;

    /**
     * 用户中心的患者用户ID
     */
    private Long ucPatientId;

    /**
     * 用户中心的医生用户ID
     */
    private Long ucDoctorId;

    /**
     * 医患关系状态 0：正常 ，1：删除
     */
    private Integer relationFlag;
}
