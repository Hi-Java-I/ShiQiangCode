package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 疗效跟踪卡片消息体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendNewFollowUpPlanCardEventMqMsg extends BaseMessage {

    private List<SendNewFollowEventMqMsg> list;
    
    private Integer sendPartitionNum;


    @Override
    public String getSerialNumber() {
        return null;
    }
}
