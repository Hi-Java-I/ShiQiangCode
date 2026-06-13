package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/11/6 11:00
 */
@Api("疗效反馈工单创建")
@Component
@Slf4j
public class FollowingFeedbackCreateEventHandler extends CreateEventHandler<DaFollowCreateEventReq, Object> {

    @Override
    public DaFollowCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DaFollowCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        checkParam(event);
        DaFollowCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        distributedLockUtil.run(() -> doHandle(event), WorkOrderEventConst.FOLLOWING_FEEDBACK_CREATE_EVENT + ":" + extraInfo.getUcPatientId() + "-" + extraInfo.getUcDoctorId());
    }

    private void doHandle(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        DaFollowCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        WorkorderInfo effectivenessEvalWorkOrder = getEffectivenessEvalWorkOrder(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId());
        if (Objects.nonNull(effectivenessEvalWorkOrder)) {
            log.warn("疗效反馈工单已存在, 不再生成工单");
            return;
        }

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            //生成工单
            WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.FOLLOWING_FEEDBACK.getCode(), request.getSource(), request.getTitle(),
                    request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
            // 保存工单流程
            saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.FOLLOWING_FEEDBACK_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
            // 触发埋点事件
            savePointEvent(workOrderInfo, request.getReason());
            event.response(workOrderInfo.getId());
        });
    }

    public WorkorderInfo getEffectivenessEvalWorkOrder(Long ucPatientId, Long ucDoctorId) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.FOLLOWING_FEEDBACK.getCode());
        queryWrapper.in("state", globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.select("id");
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        DaFollowCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "疗效反馈工单参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.notEmpty(request.getExtraInfo().getPatientMedicationScheduleId(), "用药周期id不能为空");
        Asserts.notNull(request.getExtraInfo().getPrescriptionId(), "处方id不能为空");
        Asserts.notNull(request.getExtraInfo().getFollowUpPlanCardId(), "疗效反馈卡片id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "疗效反馈工单创建已经处理过了");
    }
}
