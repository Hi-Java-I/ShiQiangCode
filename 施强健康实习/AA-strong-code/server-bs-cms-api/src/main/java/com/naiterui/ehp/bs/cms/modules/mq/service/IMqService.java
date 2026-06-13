package com.naiterui.ehp.bs.cms.modules.mq.service;

import com.drstrong.health.eventtrace.mq.model.GeneralMessage;

/**
 * @Author andy
 * @CDate 2024/11/29
 */
public interface IMqService {
    void adModifyClient(GeneralMessage message);
}