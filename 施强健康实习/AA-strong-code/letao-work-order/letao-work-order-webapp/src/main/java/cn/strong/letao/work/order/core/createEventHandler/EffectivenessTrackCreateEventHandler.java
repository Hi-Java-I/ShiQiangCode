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

@Api("疗效跟踪")
@Component
@Slf4j
public class EffectivenessTrackCreateEventHandler extends CreateEventHandler<DaFollowCreateEventReq, Object> {

    @Override
    public DaFollowCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DaFollowCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        checkParam(event);
        DaFollowCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        distributedLockUtil.run(() -> doHandle(event), WorkOrderEventConst.EFFECTIVENESS_TRACK_CREATE_EVENT + ":" + extraInfo.getUcPatientId() + "-" + extraInfo.getUcDoctorId());
    }

    public void doHandle(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        DaFollowCreateEventReq request=event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        if (hasEffectivenessTrackWorkOrder(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId(), extraInfo.getPatientMedicationScheduleId()))  {
            log.warn("疗效跟踪工单已存在, 不再生成工单");
            return;
        }

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            //生成工单
            WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.EFFECTIVENESS_TRACK.getCode(), request.getSource(), request.getTitle(),
                    request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
            //保存工单流程
            saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(request.getContent()),
                    WorkOrderEventType.EFFECTIVENESS_TRACK_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
            // 触发埋点事件
            savePointEvent(workOrderInfo, request.getReason());
            event.response(workOrderInfo.getId());
        });
    }

    private boolean hasEffectivenessTrackWorkOrder(Long ucPatientId, Long ucDoctorId, String patientMedicationScheduleId) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.EFFECTIVENESS_TRACK.getCode());
        queryWrapper.in("state", globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("extra_info->'$.patientMedicationScheduleId'", patientMedicationScheduleId);
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.last("LIMIT 1");
        queryWrapper.select("id");
        return Objects.nonNull(workorderInfoService.getOne(queryWrapper));
    }

    private void checkParam(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        DaFollowCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.notNull(request.getExtraInfo().getFollowingTimes(), "疗效跟踪第几次不能为空");
        Asserts.notBlank(request.getExtraInfo().getPatientMedicationScheduleId(), "用药周期id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "疗效跟踪已处理过了");
    }
}
