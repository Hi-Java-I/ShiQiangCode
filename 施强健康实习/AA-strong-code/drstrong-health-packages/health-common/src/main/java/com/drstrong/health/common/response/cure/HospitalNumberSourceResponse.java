package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 医院号源信息
 *
 * @Author: zsy
 * @Date: 2024/12/5 11:00
 */
@Data
public class HospitalNumberSourceResponse implements Serializable {
    @ApiModelProperty(value = "号源id")
    private String numberSourceId;
    @ApiModelProperty(value = "挂号序号")
    private String registrationNumber;
    @ApiModelProperty(value = "就诊时间：号源预计的时间")
    private String visitTime;
    @ApiModelProperty(value = "就诊时间段：号源预计的就诊时间段")
    private String visitTimeSlot;
}
