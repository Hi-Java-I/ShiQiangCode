package com.drstrong.health.assistant.mq.service.Impl.sign;

import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SignForCreateEventReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.SignForAssistantCreateMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.SIGN_FOR_ASSISTANT_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 签收工单（2024-07-30 全病程1.3）创建事件
 */
@Slf4j
@Component(SIGN_FOR_ASSISTANT_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class SignForAssistantCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    /**
     * 幂等校验
     *
     * @param request
     * @return
     */
    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        SignForAssistantCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), SignForAssistantCreateMqMsg.class);
        String s = redisTemplate.opsForValue().get(SIGN_FOR_ASSISTANT_CREATE_EVENT + StrUtil.AT + msg.getOrderSn());
        return Objects.isNull(s);
    }

    /**
     * 幂等实现
     *
     * @param request
     * @param response
     */
    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
        if (!JSON.parseObject(JSON.toJSONString(response)).get("success").toString().equals("true")) {
            log.warn("中台接口创建工单失败,request:{},response:{}", JSONObject.toJSONString(request), response);
            return;
        }
        SignForAssistantCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), SignForAssistantCreateMqMsg.class);
        redisTemplate.opsForValue().set(SIGN_FOR_ASSISTANT_CREATE_EVENT + StrUtil.AT + msg.getOrderSn(), msg.getOrderSn(), workOrderpreventRepeatexpirationTime, TimeUnit.SECONDS);
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        SignForAssistantCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), SignForAssistantCreateMqMsg.class);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByDoctorUcIdV2(msg.getUcDoctorId());
        if (Objects.nonNull(bsUserInfoVO)) {
            healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
            healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
        }

        PatientVO patientVo = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setReminder(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());
        healthExtraInfo.setSignForDate(msg.getSignForDate());
        healthExtraInfo.setOrderSn(msg.getOrderSn());

        SignForCreateEventReq signForCreateEventReq = new SignForCreateEventReq();
        signForCreateEventReq.setEventName(WorkOrderEventConstant.SIGN_FOR_ASSISTANT_CREATE_EVENT);
        signForCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        signForCreateEventReq.setRequestId(IdWorker.getId());
        signForCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        signForCreateEventReq.setSource(WorkOrderSource.SYSTEM.getCode());
        signForCreateEventReq.setProcessTitle(WorkOrderEventConstant.SIGN_FOR_FOLLOWUP_CREATE_EVENT_PROCESS_TITLE);
        signForCreateEventReq.setExtraInfo(healthExtraInfo);
        healthExtraInfo.setWorkOrderTask(WorkOrderEventConstant.SIGN_FOR_FOLLOWUP_CREATE_EVENT_WORK_ORDER_TAST);
        healthExtraInfo.setSerialNumber(msg.getSerialNumberList().iterator().next());
        cacheImCommonWorkOrder(healthExtraInfo.getUcPatientId(), healthExtraInfo.getUcDoctorId(), WorkOrderBusinessType.SIGN_FOR.getCode());
        cacheTcccCommonWorkOrder(healthExtraInfo.getUcPatientId(), WorkOrderBusinessType.SIGN_FOR.getCode());
        return (JSONObject) JSONObject.toJSON(signForCreateEventReq);
    }

}
