package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author Zan
 * @Create 2024/11/13 11:43
 * @ClassName: SmsInspectionRequest
 * @Description : 短信记录质检Request
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("短信记录质检Request")
public class SmsInspectionRequest {

    @ApiModelProperty("业务信息，这里指代工单ID")
    private Long businessId;

    @ApiModelProperty("发送人角色：1患者、2医生、3销售bd、4医生助手")
    private Integer sendPersonRole;

    @ApiModelProperty("发送人UcID")
    private String sendPersonId;

    @ApiModelProperty("接收人角色：1患者、2医生、3销售bd、4医生助手")
    private Integer receivePersonRole;

    @ApiModelProperty("接收人UcID")
    private String receiverPersonId;

    @ApiModelProperty("筛选开始时间")
    private Date startTime;

    @ApiModelProperty("筛选结束时间")
    private Date endTime;
}
