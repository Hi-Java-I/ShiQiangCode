package com.drstrong.health.assistant.service.eventTrace.aiTrack;

import com.drstrong.health.eventtrace.enums.BaseEvent;

public class AiTrackEvent implements BaseEvent {


    private String eventName;

    public AiTrackEvent(String eventName) {
        this.eventName = eventName;
    }

    @Override
    public String getCode() {
        return eventName;
    }

    @Override
    public String getName() {
        return "";
    }
}
