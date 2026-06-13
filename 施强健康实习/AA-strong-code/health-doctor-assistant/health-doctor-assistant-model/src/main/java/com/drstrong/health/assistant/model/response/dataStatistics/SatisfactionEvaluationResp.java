package com.drstrong.health.assistant.model.response.dataStatistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: zsy
 * @Date: 2024/8/31 9:38
 */
@Data
@ApiModel("满意度评价")
public class SatisfactionEvaluationResp implements Serializable {
    @ApiModelProperty("姓名")
    private String bd;
    @ApiModelProperty("满意数")
    private BigDecimal satisfaction_cnt;
    @ApiModelProperty("不满意数")
    private BigDecimal dissatisfied_cnt;
}
