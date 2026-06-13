package com.drstrong.health.assistant.model.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @author xck
 * @description RequireFollowTraceEvent
 * @since 2024/12/12
 */
public class RequireFollowTraceEvent implements BaseEvent {

    @Override
    public String getCode() {
        return EventTraceConstant.REQUIRE_FOLLOW_TRACE;
    }

    @Override
    public String getName() {
        return null;
    }
}
