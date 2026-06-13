package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @desc 处方作废请求类
 *
 * @author xushaohua
 * @date 2021-8-24
 */
@Data
@Accessors(chain = true)
public class OrderInvalidDTO {

    /**
     * 群组id
     */
    @NotEmpty(message = "群组id不能为空")
    private String groupId;

    /**
     * 消息类型
     */
    @NotNull(message = "消息类型不能为空")
    private Integer msgType;

    /**
     * 问诊id
     */
    @NotNull(message = "问诊id不能为空")
    private Long consultId;
}
