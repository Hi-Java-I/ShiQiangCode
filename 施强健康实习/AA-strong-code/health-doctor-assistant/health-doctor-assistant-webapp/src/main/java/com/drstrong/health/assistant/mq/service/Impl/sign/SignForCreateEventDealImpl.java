package com.drstrong.health.assistant.mq.service.Impl.sign;


import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SignForCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.SignForCreateMqMsg;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.SIGN_FOR_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 签收工单-创建事件
 */
@Slf4j
@Component(SIGN_FOR_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class SignForCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }


    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        SignForCreateMqMsg signForCreateMqMsg = new ObjectMapper().convertValue(request.getRequest(), SignForCreateMqMsg.class);
        SignForCreateEventReq req =  buildBaseEventInfo(request,SignForCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.SIGN_FOR.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(signForCreateMqMsg);
        req.setExtraInfo(healthExtraInfo);
        // 失效缓存
        cacheImCommonWorkOrder(healthExtraInfo.getUcPatientId(),healthExtraInfo.getUcDoctorId(),WorkOrderBusinessType.SIGN_FOR.getCode());
        cacheTcccCommonWorkOrder(healthExtraInfo.getUcPatientId(),WorkOrderBusinessType.SIGN_FOR.getCode());
        return (JSONObject) JSONObject.toJSON(req);
    }

   private HealthExtraInfo fillExtraInfo(SignForCreateMqMsg msg){
       HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
       PatientVO patientVO = fillPatientInfoExtraInfo(msg,healthExtraInfo,Boolean.FALSE);
       fillDoctorInfoExtraInfo(msg,healthExtraInfo,Boolean.FALSE);
       fillBDInfoExtraInfo(msg,healthExtraInfo,Boolean.FALSE);
       fillImInfoExtraInfo(msg,healthExtraInfo,Boolean.FALSE);
       String patientName = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
       // 工单任务文案
       healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.SIGN_TASK,patientName,msg.getSerialNumber()));
       // 随访计划
       FollowUpPlanVO followUpPlanVO = workOrderEventParent.getDaPlanId(msg.getSerialNumber());
       healthExtraInfo.setFollUpPlanId(followUpPlanVO!=null?followUpPlanVO.getId():null);
       // 处方编号
       healthExtraInfo.setSerialNumber(msg.getSerialNumber());
       // 签收日前
       healthExtraInfo.setSignForDate(msg.getSignForDate());
       // 提醒人
       healthExtraInfo.setReminder(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
       healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
       return healthExtraInfo;
   }


}
