package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.RequirementTrackingCreateEventReq;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/11/22 14:31
 */
@Api("需求跟踪工单创建")
@Component
@Slf4j
public class RequirementTrackingCreateEventHandler extends CreateEventHandler<RequirementTrackingCreateEventReq, Object> {

    @Override
    public RequirementTrackingCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, RequirementTrackingCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<RequirementTrackingCreateEventReq, Object> event) {
        checkParam(event);
        RequirementTrackingCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        distributedLockUtil.run(() -> doHandle(event), WorkOrderEventConst.REQUIREMENT_TRACKING_CREATE_EVENT + ":" + extraInfo.getUcPatientId());
    }

    private void doHandle(WorkOrderEvent<RequirementTrackingCreateEventReq, Object> event) {
        RequirementTrackingCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        WorkorderInfo effectivenessEvalWorkOrder = getEffectivenessEvalWorkOrder(extraInfo.getUcPatientId());
        if (Objects.nonNull(effectivenessEvalWorkOrder)) {
            log.warn("需求跟踪工单已存在, 不再生成工单");
            return;
        }

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            //生成工单
            WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), request.getSource(), request.getTitle(),
                    request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
            // 保存工单流程
            saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.REQUIREMENT_TRACKING_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
            // 触发埋点事件
            savePointEvent(workOrderInfo, request.getReason());
            event.response(workOrderInfo.getId());
        });
    }

    public WorkorderInfo getEffectivenessEvalWorkOrder(Long ucPatientId) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode());
        queryWrapper.in("state", globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.select("id");
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<RequirementTrackingCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        RequirementTrackingCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "需求跟踪工单参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "需求跟踪工单创建已经处理过了");
    }
}
