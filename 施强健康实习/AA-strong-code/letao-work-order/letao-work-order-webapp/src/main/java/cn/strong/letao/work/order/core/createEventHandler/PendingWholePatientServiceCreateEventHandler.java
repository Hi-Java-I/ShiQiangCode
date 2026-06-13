package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.PendingWholePatientServiceCreateEventReq;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Api("待加入全病程服务工单创建")
@Component
@Slf4j
public class PendingWholePatientServiceCreateEventHandler extends CreateEventHandler<PendingWholePatientServiceCreateEventReq, Object> {

    @Override
    public PendingWholePatientServiceCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, PendingWholePatientServiceCreateEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<PendingWholePatientServiceCreateEventReq, Object> event) {
        if (BooleanUtil.isTrue(workOrderDelFlag)) {
            throw new UnsupportedOperationException("暂不支持待加入全病程服务工单创建");
        }
        checkParam(event);

        PendingWholePatientServiceCreateEventReq req = event.request();
        HealthExtraInfo extraInfo = req.getExtraInfo();

        WorkorderInfo pendingWholePatientServiceWorkOrder = getPendingWholePatientServiceWorkOrder(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId());
        if(Objects.nonNull(pendingWholePatientServiceWorkOrder)) {
            log.warn("待加入全病程服务工单已存在, 不再生成工单");
            return;
        }

        PendingWholePatientServiceCreateEventReq request = event.request();

        //生成工单
        WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.PENDING_WHOLE_PATIENT_SERVICE.getCode(), request.getSource(), request.getTitle(),
                request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(event.request().getContent()),
                WorkOrderEventType.PENDING_WHOLE_PATIENT_SERVICE_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workOrderInfo, req.getReason());
    }

    public WorkorderInfo getPendingWholePatientServiceWorkOrder(Long ucPatientId, Long ucDoctorId) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("business_type", WorkOrderBusinessType.PENDING_WHOLE_PATIENT_SERVICE.getCode());
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }


    private void checkParam(WorkOrderEvent<PendingWholePatientServiceCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        PendingWholePatientServiceCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "待加入全病程服务参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "待加入全病程服务工单创建已经处理过了");
    }
}
