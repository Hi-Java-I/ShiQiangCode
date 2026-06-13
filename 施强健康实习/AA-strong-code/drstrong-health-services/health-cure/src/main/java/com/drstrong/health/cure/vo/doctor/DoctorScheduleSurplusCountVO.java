package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: wuheng
 * @decription:  上下午信息
 * @date: 2024/12/6 15:46
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class DoctorScheduleSurplusCountVO implements Serializable {
    private static final long serialVersionUID = -5104998311732668421L;

    @ApiModelProperty("余号")
    private String surplusCount;
    @ApiModelProperty("上午下午ID  0-上午 1-下午")
    private String amPmId;
    @ApiModelProperty("是否开放 0-停诊 1-开放")
    private String isOpen;

}
