package com.drstrong.health.assistant.model.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @Author Zan
 * @Create 2024/11/28 17:26
 * @ClassName: SubWorkOrderTraceEvent
 * @Description : 子工单埋点事件类
 */
public class SubWorkOrderTraceEvent implements BaseEvent {
    @Override
    public String getCode() {
        return EventTraceConstant.SUB_WORK_ORDER_TRACE;
    }

    @Override
    public String getName() {
        return null;
    }
}
