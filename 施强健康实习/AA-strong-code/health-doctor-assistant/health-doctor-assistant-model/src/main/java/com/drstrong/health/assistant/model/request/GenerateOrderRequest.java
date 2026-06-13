package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liping
 * @since 2021/12/23
 */
@Data
@ApiModel("创建工单请求实体类")
public class GenerateOrderRequest implements Serializable {

    @ApiModelProperty(value = "医生id", required = true)
    private Long doctorId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者id", required = true)
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("bdId")
    private Long ucBDId;

    @ApiModelProperty(value = "事件规则id", required = true)
    private String eventId;

    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;

    @ApiModelProperty(value = "工单事件触发业务id", required = true)
    private String businessId;

    @ApiModelProperty("工单事件触发业务扩展")
    private String businessExtend;

    @ApiModelProperty("备用字段")
    private String alternateField;

    @ApiModelProperty("优先级")
    private Integer priority;

    @ApiModelProperty("乐桃工单id")
    private Long LeTaoWorkOrderId;

    @ApiModelProperty(value = "发起工单内容")
    private String remark;

    @ApiModelProperty("医生姓名")
    private String ucDoctorName;

    @ApiModelProperty("BD姓名")
    private String ucBDName;

}
