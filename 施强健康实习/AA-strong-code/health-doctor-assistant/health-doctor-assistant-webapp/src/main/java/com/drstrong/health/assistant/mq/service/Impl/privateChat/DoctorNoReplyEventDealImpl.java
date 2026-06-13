package com.drstrong.health.assistant.mq.service.Impl.privateChat;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.CreatePrivateChatWorkOrderReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.model.request.DaFollowCreateEventRequest;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.drstrong.health.common.mq.PrivateChatWorkOrderMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.DOCTOR_NO_REPLY_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @ClassName DoctorNoReplyEventDealImpl
 * @Description
 * @Author xuchenkang
 * @Date 2024/4/28 17:53
 */
@Slf4j
@Component(DOCTOR_NO_REPLY_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class DoctorNoReplyEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;
    @Value("${doctor.img-url.prefix}")
    private String doctorHeadUrlPrefix;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        log.info("医生私聊工单延时构建消息request：{}", request);
        //生成BD工单
        PrivateChatWorkOrderMqMsg message = new ObjectMapper().convertValue(request.getRequest(), PrivateChatWorkOrderMqMsg.class);
        CreatePrivateChatWorkOrderReq req = new CreatePrivateChatWorkOrderReq();
        req.setEventName(DOCTOR_NO_REPLY_EVENT);
        req.setRequestId(IdWorker.getId());
        req.setPriority(WorkOrderPriority.NORMAL.getCode());
        req.setSource(WorkOrderSource.USER.getCode());
        req.setTitle(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getName());
        req.setExtraInfo(fillExtraInfo(message));

        log.info("医生私聊工单延时构建消息发送中台req：{}", req);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(PrivateChatWorkOrderMqMsg privateChatWorkOrderMqMsg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        DoctorVO doctorInfoByUcId = workOrderEventParent.getDoctorInfoByUcId(privateChatWorkOrderMqMsg.getUcDoctorId());
        healthExtraInfo.setUcDoctorId(doctorInfoByUcId.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorInfoByUcId.getName());
        healthExtraInfo.setDoctorId(doctorInfoByUcId.getId());
        healthExtraInfo.setIcon(doctorInfoByUcId.getHeadUrl() != null ? doctorHeadUrlPrefix + doctorInfoByUcId.getHeadUrl() : StringUtils.EMPTY);
        healthExtraInfo.setAssistantDoctorGroupId(privateChatWorkOrderMqMsg.getAssistantPatientGroupId());
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.DOCTOR_PRIVATE_CHAT_CREATE_TASK_DESC, Optional.ofNullable(healthExtraInfo.getUcDoctorName()).orElse("")));
        //提醒人
        healthExtraInfo.setReminder(doctorInfoByUcId.getName());
        healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR.getValue());
        return healthExtraInfo;

    }

}
