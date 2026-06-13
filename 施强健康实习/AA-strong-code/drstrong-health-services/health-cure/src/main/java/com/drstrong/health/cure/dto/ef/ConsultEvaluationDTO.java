package com.drstrong.health.cure.dto.ef;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lx
 * @date 2022/4/2 10:50
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultEvaluationDTO {

    @ApiModelProperty("评价id")
    private Long evaluationId;

    @ApiModelProperty("评价状态：0待评价，1已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("评价分值，5分制")
    private BigDecimal score;

    @ApiModelProperty("审核状态：0待审核，1审核通过，2审核不通过")
    private Integer auditStatus;

    @ApiModelProperty("是否精选 0 默认 1 精选")
    private Integer chosenStatus;

    @ApiModelProperty("评价时间")
    private Date evaluateTime;
}
