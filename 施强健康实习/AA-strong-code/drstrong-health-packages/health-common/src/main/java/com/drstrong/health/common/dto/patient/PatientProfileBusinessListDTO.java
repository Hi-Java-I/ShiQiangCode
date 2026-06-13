package com.drstrong.health.common.dto.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
@ApiModel("查询业务就诊人列表")
public class PatientProfileBusinessListDTO {

    /**
     * 业务类型：1-医生发起问诊 2-患者发起问诊 3-补充诊疗记录 4-完善用药建议 5-预约挂号（医生、健管、BD） 6-预约挂号（患者） 7-量表中心填写完确认信息 8-复诊预约
     */
    public static final int BUSINESS_CONSULT_DOCTOR_START = 1;
    public static final int BUSINESS_CONSULT_PATIENT_START = 2;
    public static final int BUSINESS_MEDICAL_RECORD = 3;
    public static final int BUSINESS_TREATMENT_ADVISE = 4;
    public static final int BUSINESS_RESERVE_HELPER = 5;
    public static final int BUSINESS_RESERVE_PATIENT = 6;
    public static final int BUSINESS_SCALE_CENTER_CONFIRM_INFORMATION = 7;
    public static final int BUSINESS_APPOINTMENT = 8;

    @ApiModelProperty("患者id 如果传了patientId 和 ucPatientId 则优先 ucPatientId 忽略该字段")
    private Long patientId;

    @ApiModelProperty("患者账号ID")
//    @NotNull(message = "患者账号ID不能为空")
    private Long ucPatientId;

    @ApiModelProperty("医生ucId")
    @NotNull(message = "医生ucId不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("业务类型")
    @NotNull(message = "业务类型：1-医生发起问诊 2-患者发起问诊 3-补充诊疗记录 4-完善用药建议 5-预约挂号（医生、健管、BD） 6-预约挂号（患者） 7-量表中心填写完确认信息 8-复诊预约")
    private Integer businessType;
}