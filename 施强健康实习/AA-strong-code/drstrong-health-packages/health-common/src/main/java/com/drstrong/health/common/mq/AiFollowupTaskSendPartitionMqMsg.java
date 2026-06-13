package com.drstrong.health.common.mq;

import com.drstrong.health.common.response.ai.AiFollowupTaskSceneResponse;
import com.drstrong.health.common.response.hospital.followup.HospitalFollowupWorkOrderMsgResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ai复诊跟踪创建mq
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiFollowupTaskSendPartitionMqMsg extends BaseMessage {

    /**
     * 发放列表
     */
    private List<AiFollowupTaskSceneResponse> sendMessageMqMsgList;

    /**
     * 发放批次
     */
    private Integer sendPartitionNum;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
