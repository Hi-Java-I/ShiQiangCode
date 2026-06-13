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
public class DoctorScheduleDayVO implements Serializable {
    private static final long serialVersionUID = -5104998311732668421L;

    /***************上午***************/
    @ApiModelProperty("挂号费")
    private String amRegistrationFee;
    @ApiModelProperty("余号")
    private String amSurplusCount;
    @ApiModelProperty("上午下午ID  0-上午 1-下午")
    private String amAmPmId;
    @ApiModelProperty("是否开放 0-停诊 1-开放")
    private String amIsOpen;
    @ApiModelProperty("排班ID")
    private String amShiftScheduleId;

    /***************下午午***************/
    @ApiModelProperty("挂号费")
    private String pmRegistrationFee;
    @ApiModelProperty("余号")
    private String pmSurplusCount;
    @ApiModelProperty("上午下午ID  0-上午 1-下午")
    private String pmAmPmId;
    @ApiModelProperty("是否开放 0-停诊 1-开放")
    private String pmIsOpen;
    @ApiModelProperty("排班ID")
    private String pmShiftScheduleId;

}
