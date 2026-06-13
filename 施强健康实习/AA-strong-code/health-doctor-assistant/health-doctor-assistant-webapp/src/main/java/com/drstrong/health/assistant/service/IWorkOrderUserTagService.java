package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.WorkOrderUserTagEntity;
import com.drstrong.health.assistant.model.request.WorkOrderUserTagDTO;
import com.drstrong.health.assistant.model.response.WorkOrderUserTagVO;
import com.drstrong.health.common.mq.CallRecordMqMsg;

/**
 * @author huangpeng
 * @description IWorkOrderUserTagService
 * @since 2024/11/21
 */

public interface IWorkOrderUserTagService extends IService<WorkOrderUserTagEntity> {

    WorkOrderUserTagVO getWorkOrderUserTagByUserId(Integer businessType, Long ucUserId);

    void updateUserTag(WorkOrderUserTagDTO workOrderUserTagDTO);

    void handleSinforCallRecord(CallRecordMqMsg message);
}
