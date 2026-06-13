package com.drstrong.health.order.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @Author: zsy
 * @Date: 2024/9/10 20:45
 */
public class OrderCreateEvent implements BaseEvent {


    @Override
    public String getCode() {
        return EventTraceConstant.RECOMMEND_TRACE_TYPE_ORDER_CREAT;
    }

    @Override
    public String getName() {
        return null;
    }
}
