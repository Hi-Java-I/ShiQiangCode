package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zzw
 * @since 2024/06/13
 */
@Data
@ApiModel("BD协助创建工单请求实体类")
public class PrescriptionDeniedEventRequest implements Serializable {

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String ucDoctorName;

    @ApiModelProperty("BD用户ID")
    private Long ucBDId;

    @ApiModelProperty("erpId")
    private String erpId;

    @ApiModelProperty("BD姓名")
    private String ucBDName;

    @ApiModelProperty("工单触发时主体角色的头像")
    private String icon;

    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;

    @ApiModelProperty("患者私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;

    @ApiModelProperty("工单任务")
    private String workOrderTask;

    @ApiModelProperty(value = "审核备注")
    private String auditRemark;

    @ApiModelProperty("推荐处方ID")
    private Long prescriptionRecomId;

    @ApiModelProperty("推荐处方编号")
    private String prescriptionRecomSn;
}
