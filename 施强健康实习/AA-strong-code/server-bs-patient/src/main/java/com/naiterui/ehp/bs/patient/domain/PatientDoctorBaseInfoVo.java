package com.naiterui.ehp.bs.patient.domain;

/**
 * @author liuqiuyi
 * @date 2025/7/8 17:49
 */

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PatientDoctorBaseInfoVo {
    private LocalDateTime bindTime;
    private Long doctorId;
    private Long ucDoctorId;
    private String doctorIdCard;
    private String doctorName;
    private Integer doctorGender;
    private String patientName;
    private String patientNickName;
    private Integer patientStatus;
    private Integer patientGender;
    private Integer patientAge;
}
