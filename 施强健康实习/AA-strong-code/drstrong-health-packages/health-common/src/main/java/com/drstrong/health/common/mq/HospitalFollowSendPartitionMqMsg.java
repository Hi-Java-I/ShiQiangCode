package com.drstrong.health.common.mq;

import com.drstrong.health.common.response.hospital.followup.HospitalFollowupWorkOrderMsgResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 合作医院随访工单消息创建mq
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalFollowSendPartitionMqMsg extends BaseMessage {

    /**
     * 发放列表
     */
    private List<HospitalFollowupWorkOrderMsgResponse> sendMessageMqMsgList;

    /**
     * 发放批次
     */
    private Integer sendPartitionNum;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
