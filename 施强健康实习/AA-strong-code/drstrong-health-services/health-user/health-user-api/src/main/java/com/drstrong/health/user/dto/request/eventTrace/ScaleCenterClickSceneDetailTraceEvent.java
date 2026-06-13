package com.drstrong.health.user.dto.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @Author Zan
 * @Create 2025/10/23 16:31
 * @ClassName: ScaleCenterClickSceneDetailTraceEvent
 * @Description : 量表测评点击进入详情页Event
 */
public class ScaleCenterClickSceneDetailTraceEvent implements BaseEvent {
    @Override
    public String getCode() {
        return EventTraceConstant.SCALE_CENTER_CLICK_SCENE_DETAIL;
    }

    @Override
    public String getName() {
        return null;
    }
}
