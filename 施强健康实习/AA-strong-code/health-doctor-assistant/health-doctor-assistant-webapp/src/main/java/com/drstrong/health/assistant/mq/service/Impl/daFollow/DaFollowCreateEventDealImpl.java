package com.drstrong.health.assistant.mq.service.Impl.daFollow;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import cn.strong.letao.work.order.model.request.invalid.FollowUpEndEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.DaFollowCreateEventRequest;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.RefundToConfirmMqMsg;
import com.drstrong.health.common.mq.workOrder.business.FollowupDateDisagreeOrUnConfirmCreateMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.BD_ASSISTANT_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @author liping
 * @since 2022/12/5
 */
@Slf4j
@Component(BD_ASSISTANT_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class DaFollowCreateEventDealImpl implements IDealEventStrategy {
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
        DaFollowCreateEventRequest followCreateEventRequest = new ObjectMapper().convertValue(request.getRequest(), DaFollowCreateEventRequest.class);
        DaFollowCreateEventReq req = new DaFollowCreateEventReq();
        req.setExtraInfo(fillExtraInfo(followCreateEventRequest));
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setPriority(WorkOrderPriority.NORMAL.getCode());
        req.setSource(WorkOrderSource.USER.getCode());
        req.setTitle(WorkOrderBusinessType.BD_ASSISTANT.getName());
        log.info("发送bd协助工单处理类：{}", req);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(DaFollowCreateEventRequest followCreateEventRequest) {
        log.info("发送bd协助工单处理类followCreateEventRequest:{}", followCreateEventRequest);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        BeanUtils.copyProperties(followCreateEventRequest, healthExtraInfo);
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.BD_FOLLOW_CREATE_WORK_ORDER_TASK_DESC, Optional.ofNullable(healthExtraInfo.getUcBDName()).orElse("")
                , Optional.ofNullable(healthExtraInfo.getUcDoctorName()).orElse(""), Optional.ofNullable(followCreateEventRequest.getRemark()).orElse("")));
        //提醒人
        healthExtraInfo.setReminder(followCreateEventRequest.getUcDoctorName());
        healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR.getValue());

        DoctorVO doctorInfoByUcId = workOrderEventParent.getDoctorInfoByUcId(followCreateEventRequest.getUcDoctorId());
        healthExtraInfo.setIcon(doctorInfoByUcId.getHeadUrl() != null ? doctorHeadUrlPrefix + doctorInfoByUcId.getHeadUrl() : StringUtils.EMPTY);
        log.info("DaFollowCreateEventDealImpl[]fillExtraInfo[]healthExtraInfo:{}", healthExtraInfo);
        return healthExtraInfo;
    }

}