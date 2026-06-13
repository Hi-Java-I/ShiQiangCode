package com.drstrong.health.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/16 9:41
 * @ClassName: PatientDoctorInfoDTO
 * @Description : 医生患者就诊人信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PatientDoctorInfoDTO {

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 患者就诊人ID
     */
    private Long patientProfileId;

    /**
     * 患者就诊人姓名
     */
    private String patientProfileName;

    /**
     * 患者就诊人首字母拼音
     */
    private String patientProfileFirstNamePinyin;
}
