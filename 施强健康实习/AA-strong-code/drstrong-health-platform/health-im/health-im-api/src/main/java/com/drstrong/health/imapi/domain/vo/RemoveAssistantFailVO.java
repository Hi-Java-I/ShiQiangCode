package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @description: 移除群成员失败信息
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Accessors(chain = true)
@Data
public class RemoveAssistantFailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *  群聊id
     */
    @ApiModelProperty(value = "群聊id",required = true)
    private String  groupId;

    /**
     *   医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    private Long doctorId;

    /**
     *  医助id
     */
    @ApiModelProperty(value = "医助id",required = true)
    private Long assistantId;

    /**
     * 失败原因
     */
    @ApiModelProperty(value = "失败原因",required = true)
    private String failMsg;
}
