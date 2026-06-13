package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description SmsMsgReadMqMsg
 * @since 2024/11/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SmsMsgReadMqMsg extends BaseMessage {

    private String smsId;

}
