package com.drstrong.health.common.mq;

import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author huangpeng
 * @description MonitoringGroupMqMsg
 * @since 2024/11/20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MonitoringGroupMqMsg extends BaseMessage {

    @ApiModelProperty("监控的群聊ID列表")
    private List<String> groupIdList;

    @ApiModelProperty("系统消息监控的消息体")
    private AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO;
}
