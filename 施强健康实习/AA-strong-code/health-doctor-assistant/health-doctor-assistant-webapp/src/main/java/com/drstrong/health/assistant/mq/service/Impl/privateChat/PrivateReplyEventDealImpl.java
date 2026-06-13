package com.drstrong.health.assistant.mq.service.Impl.privateChat;

import cn.hutool.core.util.ObjectUtil;
import cn.strong.letao.work.order.model.request.complete.PrivateReplyEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.WorkOrderCenterEventTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.PrivateChatWorkOrderMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.AllGroupMemberVO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;
import static com.drstrong.health.assistant.mq.service.Impl.privateChat.PrivateRecallEventDealImpl.DEAL_NAME;


/**
 * 私聊回复事件
 */
@Slf4j
@Component("privateReplyEventDeal")
public class PrivateReplyEventDealImpl implements IDealEventStrategy {

    public static final String DEAL_NAME = "privateReplyEvent";

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private ImServiceApi imServiceApi;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        PrivateChatWorkOrderMqMsg message = new ObjectMapper().convertValue(request.getRequest(), PrivateChatWorkOrderMqMsg.class);
        PrivateReplyEventReq req = new PrivateReplyEventReq();
        req.setRequestId(IdWorker.getId());
        req.setEventName(WorkOrderCenterEventTypeEnum.PRIVATE_REPLY.getValue());
        String assistantPatientGroupId = message.getAssistantPatientGroupId();
        if (Objects.equals(message.getUserType(), UserTypeEnum.DOCTOR_ASSISTANT.getValue())) {
            DaDoctorAssistantVO vo = workOrderEventParent.getDoctorAssistantInfo(message.getUcUserId());
            req.setType(WorkOrderConstant.REPLY_TYPE_DA);
            req.setContent(workOrderEventParent.buildDAContent(message, vo));
        } else if (Objects.equals(message.getUserType(), UserTypeEnum.ASSISTANT.getValue())) {
            BsUserInfoVO vo = workOrderEventParent.getBdInfo(message.getUcUserId());
            req.setType(WorkOrderConstant.REPLY_TYPE_BD);
            req.setContent(workOrderEventParent.buildBDContent(message, vo));
        } else if (Objects.equals(message.getUserType(), UserTypeEnum.DOCTOR_HELPER.getValue())) {
            log.info("辅助号回复私聊完成私聊工单,ucUserId:{}", message.getUcUserId());
            CommonResponse<AllGroupMemberVO> response = imServiceApi.getAllGroupMembers(assistantPatientGroupId);
            if (!response.isSuccess() || ObjectUtil.isNull(response.getData())) {
                log.warn("辅助号回复完成私聊工单异常,assistantPatientGroupId:{}", assistantPatientGroupId);
            }
            Long ucDoctorId = response.getData().getUcDoctorId();
            BsUserInfoVO vo = workOrderEventParent.getBdUserInfoByUcId(ucDoctorId);
            req.setType(WorkOrderConstant.REPLY_TYPE_BD);
            req.setContent(workOrderEventParent.buildBDContent(message, vo));
        }
        req.setAssistantPatientGroupId(assistantPatientGroupId);
        log.info("调用中台接口处理医助私聊工单接口，入参为：{}", request);
        return (JSONObject) JSONObject.toJSON(req);
    }
}
