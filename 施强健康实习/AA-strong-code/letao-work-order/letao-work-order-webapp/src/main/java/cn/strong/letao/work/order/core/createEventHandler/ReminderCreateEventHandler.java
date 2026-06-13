package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.ReminderCreateEventReq;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Api("复诊提醒创建（旧的）")
@Component
@Slf4j
public class ReminderCreateEventHandler extends CreateEventHandler<ReminderCreateEventReq,Object>{

    @Override
    public ReminderCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,ReminderCreateEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<ReminderCreateEventReq, Object> event) {
        if (BooleanUtil.isTrue(workOrderDelFlag)) {
            throw new UnsupportedOperationException("暂不支持复诊提醒（旧的）工单创建");
        }
        checkParam(event);
        ReminderCreateEventReq request=event.request();
        //生成工单
        WorkorderInfo workOrderInfo=createHealthWorkOrder(WorkOrderBusinessType.REMINDER.getCode(),request.getSource(),request.getTitle(),
                request.getPriority(),request.getRemark(),request.getExtraInfo(),request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(event.request().getContent()),
                WorkOrderEventType.REMINDER_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workOrderInfo, request.getReason());
    }

    private void checkParam(WorkOrderEvent<ReminderCreateEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        ReminderCreateEventReq request=event.request();
        Asserts.notNull(event.request(),"复诊提醒参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.notNull(request.getExtraInfo().getFollUpPlanId(), "随访计划id不能为空");
        Asserts.notNull(request.getExtraInfo().getMedicationEndTime(), "用药结束时间不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"复诊提醒工单创建已经处理过了");
    }
}
