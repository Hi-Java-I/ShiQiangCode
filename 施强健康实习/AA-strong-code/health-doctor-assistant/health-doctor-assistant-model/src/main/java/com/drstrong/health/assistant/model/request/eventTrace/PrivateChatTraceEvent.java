package com.drstrong.health.assistant.model.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @author xck
 * @description RequireFollowTraceEvent
 * @since 2024/12/12
 */
public class PrivateChatTraceEvent implements BaseEvent {

    @Override
    public String getCode() {
        return EventTraceConstant.PRIVATE_CHAT_TRACE;
    }

    @Override
    public String getName() {
        return null;
    }
}
