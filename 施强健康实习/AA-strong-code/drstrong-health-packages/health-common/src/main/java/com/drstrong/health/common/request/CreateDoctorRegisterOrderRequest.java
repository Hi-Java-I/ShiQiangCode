package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName: CreateDoctorRegisterOrderRequest
 * @Description:
 * @Author: yaofeng
 * @create: 2024-07-17 16:28
 **/
@Data
public class CreateDoctorRegisterOrderRequest implements Serializable {

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("用户中心医生ID")
    private Long doctorUserId;

    @ApiModelProperty("IM消息群组Id")
    private String messageGroupId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "bdId 监管工单可不传")
    private Long bdId;

    @ApiModelProperty(value = "bd用户中心Id 监管工单可不传")
    private Long bdUserId;

    @ApiModelProperty(value = "bderpId",hidden = true)
    private String bdErpSn;

    @ApiModelProperty(value = "bd姓名 监管工单可不传")
    private String bdUserName;

    @ApiModelProperty(value = "第一条消息ID")
    private String firstMessageId;

    @ApiModelProperty(value = "健管工单Id")
    private Long assistantWorkOrderId;

}
