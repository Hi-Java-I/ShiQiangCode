package com.drstrong.health.common.response.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MessageSendInfoResponse {

    @ApiModelProperty("消息发送人的环信id")
    private String sendFrom;

    @ApiModelProperty("发送人角色（考虑智能医助和系统发送） com.drstrong.health.common.enums.AccountTypeEnum  需要进行一次转化")
    private Integer role;

    @ApiModelProperty("发送人ucId")
    private Long userId;

    @ApiModelProperty("发送人姓名")
    private String sendFromName;

}


