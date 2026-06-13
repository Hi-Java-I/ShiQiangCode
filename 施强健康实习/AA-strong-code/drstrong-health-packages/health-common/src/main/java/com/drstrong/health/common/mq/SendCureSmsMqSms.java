package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: zsy
 * @Date: 2025/1/2 15:52
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendCureSmsMqSms extends BaseMessage {

    @ApiModelProperty(value = "预约ID")
    private Long reserveId;

}
