package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author zhangzhenwu
 */
@Accessors(chain = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImMsgAiDTO implements Serializable {

    @ApiModelProperty(value = "消息id")
    private Long msgId;

    @ApiModelProperty(value = "ai展示标识")
    private Integer aiCanReply;

}
