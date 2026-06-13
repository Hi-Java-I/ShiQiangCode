package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.AiComplaintPushEntity;

/**
 * @author chuangyin
 * @date 2025/12/23 11:24
 * @description ai投诉推送企微service
 */
public interface AiComplaintPushService extends IService<AiComplaintPushEntity> {




    //通过工单和场景类型推送企微预警消息
    void pushAiComplaintByWorkOrderId(Long workOrderId, Integer sceneType,Long ucAssistantId);


}
