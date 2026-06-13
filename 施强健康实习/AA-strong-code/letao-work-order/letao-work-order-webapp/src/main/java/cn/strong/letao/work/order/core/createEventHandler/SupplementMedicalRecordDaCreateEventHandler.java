package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.date.LocalDateTimeUtil;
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

import java.time.LocalDateTime;
import java.util.Objects;

@Api("填写诊断及复诊日期健管工单创建")
@Component
@Slf4j
public class SupplementMedicalRecordDaCreateEventHandler extends CreateEventHandler<DaFollowCreateEventReq, Object> {

    @Override
    public DaFollowCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DaFollowCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        checkParam(event);

        DaFollowCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();

        distributedLockUtil.run(() -> doHandle(event), WorkOrderEventConst.SUPPLEMENT_MEDICAL_RECORD_DA_CREATE_EVENT + ":" + extraInfo.getUcPatientId() + "-" + extraInfo.getUcDoctorId());
    }

    private void doHandle(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        DaFollowCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        WorkorderInfo supplementMedicalRecordDaWorkOrder = getSupplementMedicalRecordDaWorkOrder(extraInfo.getUcDoctorId(), extraInfo.getUcPatientId());
        if (Objects.nonNull(supplementMedicalRecordDaWorkOrder)) {
            log.warn("填写诊断及复诊日期健管工单已存在, 不再生成工单");
            event.response(supplementMedicalRecordDaWorkOrder.getId());
            return;
        }

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            //生成工单
            WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode(), request.getSource(), request.getTitle(),
                    request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
            // 保存工单流程
            saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(request.getContent()),
                    WorkOrderEventType.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
            // 触发埋点事件
            savePointEvent(workOrderInfo, request.getReason());
            event.response(workOrderInfo.getId());
        });
    }

    public WorkorderInfo getSupplementMedicalRecordDaWorkOrder(Long ucDoctorId, Long ucPatientId) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode());
        queryWrapper.ge("created_on", LocalDateTimeUtil.beginOfDay(LocalDateTime.now()));
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.select("id");
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        DaFollowCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "填写诊断及复诊日期健管工单参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "填写诊断及复诊日期健管工单创建已经处理过了");
    }
}
