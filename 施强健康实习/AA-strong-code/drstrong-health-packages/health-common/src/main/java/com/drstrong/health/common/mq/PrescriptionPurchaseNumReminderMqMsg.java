package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

@Data
public class PrescriptionPurchaseNumReminderMqMsg extends BaseMessage {

    @ApiModelProperty(value = "bd对应医生未购买处方数量")
    @Deprecated
    private Map<Long, Long> bdDoctorToRecomNumMap;

    @ApiModelProperty("bdUcId")
    private Long bdUcId;

    @ApiModelProperty("医生未购买处方数量")
    private Long num;
}
