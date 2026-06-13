package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @author zzw
 * @desc 评价
 * @date 2023-02-07
 */
@Data
@Accessors(chain = true)
public class EvaluationDTO {

    /**
     * 消息id
     */
    @NotNull(message = "消息id不能为空")
    private Long msgId;

    /**
     * 随访结果
     */
    private Integer flowResultStatus;

    /**
     * 满意度评价结果
     */
    private Integer evaluateResult;

    /**
     * 用药结束时间
     */
    private String medicationEndDate;
}
