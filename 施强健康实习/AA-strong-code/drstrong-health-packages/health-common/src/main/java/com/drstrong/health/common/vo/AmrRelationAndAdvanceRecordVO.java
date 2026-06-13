package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AmrRelationAndAdvanceRecordVO {

    @ApiModelProperty("关联表")
    private Long amrId;

    @ApiModelProperty("预病历ID/用药建议ID")
    private Long advanceMedicalRecordId;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("发送状态 0：已发送 1：未发送")
    private Integer sendState;

    @ApiModelProperty("认领状态 0：未认领 1：已认领")
    private Integer receiveState;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生uc_id")
    private Long ucDoctorId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者uc_id")
    private Long ucPatientId;

    @ApiModelProperty("分享类型")
    private Integer shareType;

    @ApiModelProperty("分享手机号")
    private String sharePhone;

    @ApiModelProperty("分享str")
    private String shareStr;

    @ApiModelProperty("陪诊记录ID")
    private Long accompanyPatientsRecordId;

    @ApiModelProperty("类型1：西药联合，2：配方颗粒，3：用药建议")
    private Integer medicalRecordtype;

    @ApiModelProperty("预病历状态 0：待确认 1：已确认 2:驳回 3:已失效")
    private Integer recordState;

    @ApiModelProperty("用药建议完善信息状态 0：未确认 1：已完善")
    private Integer informationState;

}
