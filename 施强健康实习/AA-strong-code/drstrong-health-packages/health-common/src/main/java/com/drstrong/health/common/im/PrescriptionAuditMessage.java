package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 处方审核通过透传消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionAuditMessage implements ImMessage, Serializable {

    @ApiModelProperty("消息id")
    private String msgId;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

}
