package com.drstrong.health.assistant.mq.service;

public interface IDealCreateStrategy extends IDealEventStrategy{
    /**
     * 更新推送工单引擎表
     */
    void updateDaWorkOrderDataRecord();
}
