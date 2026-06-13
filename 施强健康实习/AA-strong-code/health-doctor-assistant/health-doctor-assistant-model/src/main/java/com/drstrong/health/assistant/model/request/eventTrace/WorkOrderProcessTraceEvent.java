package com.drstrong.health.assistant.model.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @Author Zan
 * @Create 2024/11/21 9:21
 * @ClassName: WorkOrderProcessTraceEvent
 * @Description : 复诊提醒工单处理痕迹
 */
public class WorkOrderProcessTraceEvent implements BaseEvent {
    @Override
    public String getCode() {
        return EventTraceConstant.WORK_ORDER_PROCESS_TRACE;
    }

    @Override
    public String getName() {
        return null;
    }
}
