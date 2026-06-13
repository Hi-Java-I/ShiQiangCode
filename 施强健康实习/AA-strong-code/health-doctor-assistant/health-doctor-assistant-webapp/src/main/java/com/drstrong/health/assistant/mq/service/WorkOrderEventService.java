package com.drstrong.health.assistant.mq.service;


import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.mq.CommonImEventMqMsg;
import com.drstrong.health.common.mq.CommonInvalidEventMqMsg;

public interface WorkOrderEventService {

    /**
     * 发送事件
     */
    String sendEventHandle(WorkOrderEventRequest request);

    /**
     * 公共IM/虚拟电话事件
     * @param message
     */
    void commonCommonInvalidEvent(CommonInvalidEventMqMsg message);

    void commonImEventMqMsg(CommonImEventMqMsg message);
}

