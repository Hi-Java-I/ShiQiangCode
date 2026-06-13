package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EffectiveScanAuditMqMsg extends BaseMessage {

    private static final long serialVersionUID = 5538647587629802847L;

    @ApiModelProperty(value = "审核人类型：0-系统，1-健管")
    private Integer auditPersonType;

    @ApiModelProperty(value = "审核人用户中心id")
    private Long auditUcUserId;

    @ApiModelProperty(value = "审核触发点：1-扫码，2-开具处方，3-补充诊疗记录，4-确定复诊日期，5-健管完成工单 8-核销预约单")
    private Integer triggerType;

    @ApiModelProperty(value = "审核触发时间/业务发生时间")
    private Date triggerDate;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "扫码id")
    private Long scanId;

    @ApiModelProperty(value = "预约单id")
    private Long cureReserveId;

    @ApiModelProperty("关联处方/门诊病历诊断")
    private String diagnosis;

    @ApiModelProperty(value = "处方类型")
    private Integer recomType;

    @ApiModelProperty(value = "处方id")
    private Long recomId;

    @ApiModelProperty(value = "业务产生关系人类型")
    private Integer uploadType;

    @ApiModelProperty(value = "门诊病历id")
    private String patientDiseaseId;

    @ApiModelProperty(value = "工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "是否无需复诊")
    private Boolean notNeedReserve;

    @ApiModelProperty(value = "业务产生时间")
    private Date businessCreateDate;

    @ApiModelProperty(value = "未确认角色类型")
    private Integer waitForConfirmAccountType;

    @ApiModelProperty("是否核销入参，核销数据预约单状态为已完成。0-其他入参，1-核销入参")
    private Integer writeOffPassFlag;

}
