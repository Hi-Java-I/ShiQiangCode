package com.drstrong.health.common.mq;

import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description DelaySendSignForImMsgMqMsg
 * @since 2024/11/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DelaySendSignForImMsgMqMsg extends BaseMessage {

    private AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO;
}
