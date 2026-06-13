package com.drstrong.health.order.model.vo;

import lombok.Data;

import java.util.Date;

@Data
public class MedicationRecomInfoVO {

    /** 处方ID */
    private Long recommendId;
    /** 医生姓名 */
    private String doctorName;
    /** 患者姓名 */
    private String patientName;
    /** 患者年龄 */
    private Integer patientAge;
    /** 患者性别 */
    private Integer patientGender;
    /** 医生备案医院ID */
    private Long recordHospitalId;
    /** 医生科室 */
    private String departmentName;
    /** 医生电子签名时间 */
    private Date doctorSignTime;
    /** 药师姓名 */
    private String pharmacistName;
    /** 药师电子签名时间 */
    private Date pharmacistSignTime;
    /** B2C处方提示 */
    private String tips;
}
