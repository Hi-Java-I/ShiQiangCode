package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 批量恢复患者，解除群禁言
 * @author: xushaohua
 * @date: 2021-9-7
 */
@Accessors(chain = true)
@Data
public class BatchUnblockSendDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *   医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    @NotNull(message = "医生id不能为空")
    private Long doctorId;

    /**
     *  医助id  当换绑医助时传新的医助id
     */
    @ApiModelProperty(value = "被解禁的患者ids",required = true)
    @Size(min = 1, message = "被解禁的患者不能为空")
    private List<Long> patientUserIds;
}
