package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zhangzhenwu
 * @since 2024/04/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BatchMsgVO {

    @ApiModelProperty(value = "群Id", required = true)
    private String groupId;

    @ApiModelProperty(value = "消息id", required = true)
    private String msgId;
}
