package com.drstrong.health.assistant.strategy.ai.workOrder.impl;

import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.enums.NewGroupTypeEnum;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.model.request.ai.workOrder.AiWorkOrderCreateReq;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.strategy.ai.workOrder.IAiWorkOrderStrategy;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.mq.PrivateChatWorkOrderMqMsg;
import com.drstrong.health.imapi.api.ImServiceApi;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * @author dmg
 */
@Slf4j
@Component("huihuiPrivateChat_issuance_workOrder")
public class AiPrivateChatWorkOrderImpl implements IAiWorkOrderStrategy {

    @Resource
    private WorkOrderEventService workOrderEventService;
    @Resource
    private ImServiceApi imServiceApi;

    @Override
    public Set<Long> createWorkOrders(AiWorkOrderCreateReq req) {
        Set<Long> workOrderIds = new HashSet<>();
        // 查询患者-医生私聊群ID
        String assistantPatientGroupId = null;

        CommonResponse<PatientGroupChatIdDTO> resp = imServiceApi.getPatientGroupChatIdByGroupType(req.getUcPatientId(), req.getUcDoctorId(),
                        ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (resp != null && resp.isSuccess() && resp.getData() != null) {
            assistantPatientGroupId = resp.getData().getPrivateGroupId();
        }

        // 组装“患者私聊健管工单创建事件”的请求体
        PrivateChatWorkOrderMqMsg msg = new PrivateChatWorkOrderMqMsg();
        msg.setUcPatientId(req.getUcPatientId());
        msg.setUcDoctorId(req.getUcDoctorId());
        msg.setAssistantPatientGroupId(assistantPatientGroupId);
        msg.setChatSummaryId(req.getChatSummaryId());
        msg.setIsComplaint(req.getIsComplaint());
        WorkOrderEventRequest<PrivateChatWorkOrderMqMsg> request = new WorkOrderEventRequest<>();
        request.setEventName(WorkOrderEventConstant.PATIENT_CHET_WORK_ORDER_CREATE_EVENT);
        request.setRequest(msg);

        // 发送事件创建工单
        String workOrderId = workOrderEventService.sendEventHandle(request);
        if (workOrderId != null) {
            workOrderIds.add(Long.valueOf(workOrderId));
        }
        return workOrderIds;
    }
}