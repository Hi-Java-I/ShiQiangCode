package com.drstrong.health.message.tccc.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lx
 * @date 2023/2/1 10:40
 */
@Data
@ApiModel("通话总时长VO")
public class TotalCallDurationVO {
    @ApiModelProperty("总时长，单位秒")
    private Long totalSeconds;
}
