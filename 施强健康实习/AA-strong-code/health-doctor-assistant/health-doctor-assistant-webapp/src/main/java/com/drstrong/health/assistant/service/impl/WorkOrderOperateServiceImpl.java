package com.drstrong.health.assistant.service.impl;

import com.drstrong.health.assistant.model.request.workOrder.FinishOrderV2Request;
import com.drstrong.health.assistant.model.request.workOrder.HandleOrderV2Request;
import com.drstrong.health.assistant.model.request.workOrder.TransferOrderV2Request;
import com.drstrong.health.assistant.model.response.FinishWorkOrderReturnVO;
import com.drstrong.health.assistant.model.response.GroupChatIdVO;
import com.drstrong.health.assistant.model.response.OperateWorkOrderReturnVO;
import com.drstrong.health.assistant.service.IWorkOrderOperateService;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author liping
 * @version 1.0
 * @title WorkOrderOperateServiceImpl
 * @description
 * @create 2023/11/21
 */
@Service
@Slf4j
public class WorkOrderOperateServiceImpl implements IWorkOrderOperateService {

    @Override
    public Result<OperateWorkOrderReturnVO> transferOrder(TransferOrderV2Request request) {
        return null;
    }

    @Override
    public Result<GroupChatIdVO> handelWorkOrder(HandleOrderV2Request request) {
        return null;
    }

    @Override
    public Result<FinishWorkOrderReturnVO> finishWorkOrder(FinishOrderV2Request request) {
        return null;
    }

}
