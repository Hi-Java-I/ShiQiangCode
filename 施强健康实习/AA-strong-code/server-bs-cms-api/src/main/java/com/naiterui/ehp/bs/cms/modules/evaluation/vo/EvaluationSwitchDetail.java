package com.naiterui.ehp.bs.cms.modules.evaluation.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author xushaohua
 * @since 2022/8/13
 */
@Data
public class EvaluationSwitchDetail {

    @ApiModelProperty(value = "满意度开关:0 关 1开")
    private Integer evaluationFlag;

    @ApiModelProperty(value = "锦旗开关:0 关 1开")
    private Integer pennantFlag;

}
