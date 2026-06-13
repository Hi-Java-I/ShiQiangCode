package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.PendingWholePatientServiceCreateEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.PendingWholePatientServiceInvalidEventReq;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * @author Mars
 * @date 2023/10/31 19:06
 */
@Api("待加入全病程服务工单失效")
@Component
public class PendingWholePatientServiceInvalidEventHandler extends InvalidCommonEventHandler<PendingWholePatientServiceInvalidEventReq, Object> {
    @Resource
    private PendingWholePatientServiceCreateEventHandler pendingWholePatientServiceCreateEventHandler;


    @Override
    public PendingWholePatientServiceInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, PendingWholePatientServiceInvalidEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<PendingWholePatientServiceInvalidEventReq, Object> event) {
        checkParam(event);
        PendingWholePatientServiceInvalidEventReq request = event.request();
        WorkorderInfo workorderInfo = pendingWholePatientServiceCreateEventHandler.getPendingWholePatientServiceWorkOrder(request.getUcPatientId(), request.getUcDoctorId());
        if (workorderInfo == null) {
            return;
        }
        //处理中失效
        if (WorkOrderState.DOING.getCode().equals(workorderInfo.getState())) {
            globalCommonEventHandler.dealDoingInvalidBatch(Collections.singletonList(workorderInfo));
            return;
        }
        Integer beforeState = workorderInfo.getState();
        updateWorkOrderInfo(workorderInfo, SecondStateEnum.CONDITION_INVALID.getCode());
        saveInvalidWorkOrderProcess(workorderInfo, WorkOrderEventType.PENDING_WHOLE_PATIENT_SERVICE_INVALID_EVENT.getCode(), beforeState);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, request.getReason());
    }

    private void checkParam(WorkOrderEvent<PendingWholePatientServiceInvalidEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        PendingWholePatientServiceInvalidEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }
}
