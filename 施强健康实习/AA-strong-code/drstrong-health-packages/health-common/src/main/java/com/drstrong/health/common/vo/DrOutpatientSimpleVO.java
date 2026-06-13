package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 医生排班信息VO
 */
@Accessors(chain = true)
@Data
@ApiModel("医生排班信息VO")
public class DrOutpatientSimpleVO {

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("预约挂号开关:0-开，1-关")
    private Integer registerFlag;

    @ApiModelProperty("出诊状态:0-出诊中(当天有排班) 1-未排班(有预约通道,当天无排班) 2-未设置")
    private Integer outPatientStatus;

    @ApiModelProperty("出诊时间")
    private List<String> consultationTimes;

}