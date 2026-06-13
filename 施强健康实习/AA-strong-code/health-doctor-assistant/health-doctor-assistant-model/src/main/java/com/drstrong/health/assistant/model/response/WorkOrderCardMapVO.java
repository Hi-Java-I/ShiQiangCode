package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author liping
 * @since 2022/9/13
 */
@Data
@ApiModel(value = "WorkOrderVO", description = "工单列表信息")
public class WorkOrderCardMapVO {

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("工单业务类型")
    private Integer workOrderType;

    @ApiModelProperty("工单类型")
    private String workOrderTypeStr;

    @ApiModelProperty(value = "工单生成时间", hidden = true)
    private LocalDateTime createDate;

    @ApiModelProperty(value = "工单完成/失效时间", hidden = true)
    private LocalDateTime completeDate;

    @ApiModelProperty(value = "工单过期时间", hidden = true)
    private LocalDateTime timeOutDate;

    @ApiModelProperty(value = "状态更新时间", hidden = true)
    private LocalDateTime statusUpdateDate;

    @ApiModelProperty("生成距今时间")
    private String createDateStr;

    @ApiModelProperty("过期时间")
    private String timeOutDateStr;

    @ApiModelProperty("完成/失效时间")
    private String endDateStr;

    @ApiModelProperty(value = "工单状态", hidden = true)
    private Integer workOrderStatus;

    @ApiModelProperty("工单状态")
    private String workOrderStatusStr;

    @ApiModelProperty("工单展示内容")
    private String workOrderShowStr;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("群聊id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群id")
    private String assistantPatientGroupId;

}
