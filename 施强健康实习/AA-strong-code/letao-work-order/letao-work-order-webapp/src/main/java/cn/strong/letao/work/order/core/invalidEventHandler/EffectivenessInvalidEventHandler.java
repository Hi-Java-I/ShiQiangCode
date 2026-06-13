package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.EffectivenessCreateEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.EffectivenessInvalidEventReq;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author Mars
 * @date 2023/9/9 10:27
 */
@Api("疗效判定失效")
@Component
@Deprecated
public class EffectivenessInvalidEventHandler extends InvalidCommonEventHandler<EffectivenessInvalidEventReq, Object> {

    @Resource
    private EffectivenessCreateEventHandler effectivenessCreateEventHandler;

    @Override
    public EffectivenessInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, EffectivenessInvalidEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<EffectivenessInvalidEventReq, Object> event) {
        checkParam(event);
        EffectivenessInvalidEventReq request = event.request();
        WorkorderInfo workorderInfo = effectivenessCreateEventHandler.getEffectivenessWorkOrder(
                request.getUcPatientId(), request.getUcDoctorId(), request.getPrescriptionId());
        Asserts.notNull(workorderInfo, "找不到对应的疗效判定工单，无法失效");
        List<WorkorderInfo> workOrderInfoList = Collections.singletonList(workorderInfo);
        globalCommonEventHandler.invalidWorkOrderBatchWithExtraInfo(workOrderInfoList, SecondStateEnum.CONDITION_INVALID.getCode(), WorkOrderEventType.EFFECTIVENESS_INVALID_EVENT);
        globalCommonEventHandler.bdWorkOrderInvalidNoticeHealth(workOrderInfoList);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workOrderInfoList, request.getReason()));
    }

    private void checkParam(WorkOrderEvent<EffectivenessInvalidEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        EffectivenessInvalidEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }
}
