package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.event;

import lombok.Data;

import java.io.Serializable;

@Data
public class DetailDockingEvent<T> implements Serializable {

    private Integer eventType;

    private String eventId;

    private T dockingEvent;

}
