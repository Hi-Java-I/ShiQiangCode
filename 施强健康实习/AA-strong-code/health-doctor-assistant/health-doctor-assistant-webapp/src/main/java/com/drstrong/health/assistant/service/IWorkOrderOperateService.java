package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.model.request.workOrder.FinishOrderV2Request;
import com.drstrong.health.assistant.model.request.workOrder.HandleOrderV2Request;
import com.drstrong.health.assistant.model.request.workOrder.TransferOrderV2Request;
import com.drstrong.health.assistant.model.response.FinishWorkOrderReturnVO;
import com.drstrong.health.assistant.model.response.GroupChatIdVO;
import com.drstrong.health.assistant.model.response.OperateWorkOrderReturnVO;
import com.drstrong.health.common.model.Result;

/**
 * @author liping
 * @version 1.0
 * @title IWorkOrderOperateService
 * @description
 * @create 2023/11/21
 */
public interface IWorkOrderOperateService {

    Result<OperateWorkOrderReturnVO> transferOrder(TransferOrderV2Request request);

    Result<GroupChatIdVO> handelWorkOrder(HandleOrderV2Request request);

    Result<FinishWorkOrderReturnVO> finishWorkOrder(FinishOrderV2Request request);


}
