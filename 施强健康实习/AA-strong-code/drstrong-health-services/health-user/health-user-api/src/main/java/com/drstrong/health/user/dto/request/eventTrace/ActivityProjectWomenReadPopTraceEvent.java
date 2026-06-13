package com.drstrong.health.user.dto.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @ClassName ActivityProjectTraceEvent
 * @Description
 * @Author xuchenkang
 * @Date 2025/9/9 16:43
 */
public class ActivityProjectWomenReadPopTraceEvent implements BaseEvent {

    @Override
    public String getCode() {
        return EventTraceConstant.ACTIVITY_PROJECT_WOMEN_READ_POPULAR_SCIENCE;
    }

    @Override
    public String getName() {
        return null;
    }
}
