package com.drstrong.health.assistant.model.request;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderEventRequest<T> extends BaseMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * @see com.drstrong.health.assistant.constants.WorkOrderEventConstant
     */
    private String eventName;

    /**
     * @see com.drstrong.health.common.mq
     */
    private T request;

    /**
     * 是否发送事件标识
     */
    private boolean sendEvent = true;

}
