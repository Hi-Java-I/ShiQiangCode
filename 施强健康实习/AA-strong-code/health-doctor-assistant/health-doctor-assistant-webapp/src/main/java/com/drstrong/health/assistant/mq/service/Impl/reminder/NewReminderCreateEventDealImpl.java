package com.drstrong.health.assistant.mq.service.Impl.reminder;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.SubWorkOrder;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.mq.workOrder.business.FollowUpRemindCreateNewMqMsg;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 复诊提醒(新)创建事件
 */
@Slf4j
@Component(WorkOrderEventConst.NEW_FOLLOWUP_REMINDER_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class NewReminderCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Autowired
    WorkOrderEventParent workOrderEventParent;

    @Autowired
    ImServiceApi imServiceApi;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        FollowUpRemindCreateNewMqMsg newFollowUpRemindCreateMqMsg = new ObjectMapper().convertValue(request.getRequest(), FollowUpRemindCreateNewMqMsg.class);
        SaleCreateEventReq req = buildBaseEventInfo(request, SaleCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.FOLLOWUP_REMINDER.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(newFollowUpRemindCreateMqMsg);
        req.setProcessTitle(String.format(DoctorAssistantConstant.FOLLOW_UP_REMIND_WORK_ORDER_NEW_TASK, newFollowUpRemindCreateMqMsg.getRemindNum()));
        req.setExtraInfo(healthExtraInfo);
        req.setBelongUserErpSn(healthExtraInfo.getErpSn());
        return (JSONObject) JSONObject.toJSON(req);
    }


    private HealthExtraInfo fillExtraInfo(FollowUpRemindCreateNewMqMsg msg) {
        log.info("复诊提醒(新)构造HealthExtraInfo：{}", msg);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        DoctorVO doctorVO = fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillDoctorReminder(healthExtraInfo, doctorVO);
//        healthExtraInfo.setPatientMedicationScheduleId(msg.getPatientMedicationScheduleId());
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.FOLLOW_UP_REMIND_WORK_ORDER_TASK_NEW_TASK, null == doctorVO.getName() ? "" : doctorVO.getName(), msg.getRemindNum()));

        // 构建子待办信息
        List<SubWorkOrder> subWorkOrders = buildSubWorkOrder(msg.getCureReserveIds());
        healthExtraInfo.setSubWorkOrder(subWorkOrders);
        return healthExtraInfo;
    }

    private List<SubWorkOrder> buildSubWorkOrder(Set<Long> cureReserveIds) {
        List<SubWorkOrder> subWorkOrders = new ArrayList<>();
        if (CollectionUtil.isEmpty(cureReserveIds)) {
            return subWorkOrders;
        }

        CureReserveOrderNewRequest request = new CureReserveOrderNewRequest();
        request.setIdList(new ArrayList<>(cureReserveIds));
        List<CureReserveInfoResponse> list = cureFeignPlus.baseDetailList(request);
        Map<Long, List<CureReserveInfoResponse>> cureMap = list.stream().collect(Collectors.groupingBy(CureReserveInfoResponse::getUcPatientId));
        for (Long ucPatientId : cureMap.keySet()) {
            List<CureReserveInfoResponse> cureReserveInfoResponses = cureMap.get(ucPatientId);
            String cureReserveIdsStr = cureReserveInfoResponses.stream().map(CureReserveInfoResponse::getReserveId)
                    .map(String::valueOf).collect(Collectors.joining(","));
            SubWorkOrder subWorkOrder = new SubWorkOrder();
            subWorkOrder.setUcPatientId(ucPatientId);
            subWorkOrder.setUcPatientName(cureMap.get(ucPatientId).get(0).getPatientName());
            subWorkOrder.setCureReserveIds(cureReserveIdsStr);
            subWorkOrders.add(subWorkOrder);
        }
        return subWorkOrders;
    }

}
