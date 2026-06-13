package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.HospitalFollowupCreateEventReq;
import cn.strong.letao.work.order.model.request.create.RequirementTrackingCreateEventReq;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author: xck
 * @Date: 2025/07/01 14:31
 */
@Api("随访任务工单创建")
@Component
@Slf4j
public class HospitalFollowUpCreateEventHandler extends CreateEventHandler<HospitalFollowupCreateEventReq, Object> {

    @Override
    public HospitalFollowupCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, HospitalFollowupCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<HospitalFollowupCreateEventReq, Object> event) {
        checkParam(event);
        HospitalFollowupCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        distributedLockUtil.run(() -> doHandle(event), WorkOrderEventConst.HOSPITAL_FOLLOW_UP_CREATE_EVENT + ":" + extraInfo.getUcPatientId());
    }

    private void doHandle(WorkOrderEvent<HospitalFollowupCreateEventReq, Object> event) {
        HospitalFollowupCreateEventReq request = event.request();
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            //生成工单
            WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.HOSPITAL_FOLLOW_UP.getCode(), request.getSource(), request.getTitle(),
                    request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
            // 保存工单流程
            saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.HOSPITAL_FOLLOW_UP_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
            // 触发埋点事件
            savePointEvent(workOrderInfo, request.getReason());
            event.response(workOrderInfo.getId());
        });
    }

    private void checkParam(WorkOrderEvent<HospitalFollowupCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        HospitalFollowupCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "随访任务工单参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "随访任务工单创建已经处理过了");
    }
}