package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("示例请求实体类")
public class WorkOrderVO implements Serializable {

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("待提醒人")
    private String beRemindedUser;

    @ApiModelProperty("代办事项")
    private String eventContent;

    @ApiModelProperty("代办类型")
    private String eventTypeContent;

    @ApiModelProperty("待提醒人类型：0：患者，1：医生")
    private Integer beRemindedType;

    @ApiModelProperty("用户中心医生id")
    private Long ucDoctorId;

    @ApiModelProperty("用户中心医生名")
    private String ucDoctorName;

    @ApiModelProperty("用户中心患者id")
    private Long ucPatientId;

    @ApiModelProperty("用户中心患者名")
    private String ucPatientName;

    @ApiModelProperty("工单状态 ：空 ：全部 1：待分配 2 待处理 3 处理中 4 已完成 5 已失效")
    private Integer orderStatus;

    @ApiModelProperty("工单状态 ：1：待分配 2 待处理 3 处理中 4 已完成 5 已失效")
    private String orderStatusContent;

    @ApiModelProperty("是否临观量表 0否 1是")
    private Integer activityFlag;

    @ApiModelProperty("处方类型：0：线上  1：线下")
    private Integer prescriptionType;

    @ApiModelProperty("分配时间")
    private String manageAllotTimeString;

    @ApiModelProperty("结束时间")
    private String manageEndTimeString;

    @ApiModelProperty("开始处理工单时间")
    private String manageStartTimeString;

    @ApiModelProperty("工单过期时间")
    private String manageExpireTimeString;

    @ApiModelProperty("工单创建时间")
    private String createdAtString;

    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("处方笺编号")
    private String serialNumber;

    @ApiModelProperty("转交标识：0-未转交，1-转交")
    private Integer transferFlag;

    @ApiModelProperty("转交id")
    private Long transferId;

    @ApiModelProperty("优先级")
    private Integer priority;

    @ApiModelProperty("事件id")
    private String eventId;

    @ApiModelProperty("工单业务id")
    private String businessId;

}
