package com.drstrong.health.common.mq.workOrder.base;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;
import java.util.Map;

/**
 * @author liping
 * @version 1.0
 * @title DaWorkOrderPoolDealMqMsg
 * @description
 * @create 2023/11/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DaWorkOrderPoolDealMqMsg extends BaseMessage {

    /**
     * 在线健管工单缓冲池
     */
    private Map<String, List<Long>> onDutyDoctorAssistantBufferPool;

}
