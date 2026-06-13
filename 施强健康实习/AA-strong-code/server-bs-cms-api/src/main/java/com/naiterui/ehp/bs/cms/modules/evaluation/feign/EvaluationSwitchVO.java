package com.naiterui.ehp.bs.cms.modules.evaluation.feign;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EvaluationSwitchVO {

    @ApiModelProperty(value = "满意度开关:0 关 1开")
    private Integer pennant;

    @ApiModelProperty(value = "锦旗开关:0 关 1开")
    private Integer evaluation;
}
