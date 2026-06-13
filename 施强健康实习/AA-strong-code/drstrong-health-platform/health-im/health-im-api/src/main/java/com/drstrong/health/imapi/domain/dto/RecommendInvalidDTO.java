package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @desc 处方作废请求类
 *
 * @author xushaohua
 * @date 2021-8-24
 */
@Data
@Accessors(chain = true)
public class RecommendInvalidDTO {

    /**
     * 消息id
     */
    @NotNull(message = "消息id不能为空")
    private Long msgId;
}
