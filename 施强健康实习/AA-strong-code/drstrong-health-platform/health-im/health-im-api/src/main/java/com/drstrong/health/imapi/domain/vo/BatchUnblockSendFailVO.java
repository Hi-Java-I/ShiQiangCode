package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @description: 批量恢复患者，解除群禁言
 * @author: xushaohua
 * @date: 2021-9-7
 */
@Accessors(chain = true)
@Data
public class BatchUnblockSendFailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *   医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    private Long doctorId;

    /**
     *  医助id  当换绑医助时传新的医助id
     */
    @ApiModelProperty(value = "被解禁的患者id",required = true)
    private Long patientUserId;

    /**
     *  医生和患者的群聊id
     */
    @ApiModelProperty(value = "群组id，查不到时为空",required = false)
    private String groupId;

    /**
     *  解除禁言失败原因
     */
    @ApiModelProperty(value = "解除禁言失败原因",required = true)
    private String  failMsg;
}
