package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description CheckSignForImAndSmsReadMqMsg
 * @since 2024/11/20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CheckSignForImAndSmsReadMqMsg extends BaseMessage {

    public static final Integer CHECK_IM_READ = 0;

    public static final Integer CHECK_SMS_READ = 1;

    @ApiModelProperty("校验信息")
    @Builder.Default
    private Integer checkSwich = CHECK_IM_READ;

    @ApiModelProperty("订单签收消息")
    private CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg;
}
