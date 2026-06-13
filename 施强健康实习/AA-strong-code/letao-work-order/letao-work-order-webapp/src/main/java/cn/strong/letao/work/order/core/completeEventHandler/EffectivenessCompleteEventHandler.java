package cn.strong.letao.work.order.core.completeEventHandler;

import cn.hutool.core.lang.Assert;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.core.createEventHandler.EffectivenessCreateEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.EffectivenessCompleteEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;

/**
 * @author Mars
 * @date 2023/9/9 10:26
 */
@Api("疗效判定工单完成")
@Component
public class EffectivenessCompleteEventHandler extends BaseCompleteEventHandler<EffectivenessCompleteEventReq, Object> {
    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private EffectivenessCreateEventHandler effectivenessCreateEventHandler;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public EffectivenessCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, EffectivenessCompleteEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<EffectivenessCompleteEventReq, Object> event) {
        checkParam(event);
        EffectivenessCompleteEventReq request = event.request();
        WorkorderInfo workorderInfo = effectivenessCreateEventHandler.getEffectivenessWorkOrder(
                request.getUcPatientId(), request.getUcDoctorId(), request.getPrescriptionId());
        Asserts.notNull(workorderInfo, "找不到对应的疗效判定工单，无法完成");
        // 更新工单信息
        updateWorkOrderInfo(workorderInfo);
        // 保存工单流程
        saveWorkOrderProcess(workorderInfo, request);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_COMPLETE_EVENT, request.getReason());
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
    }

    private void saveWorkOrderProcess(WorkorderInfo workorderInfo, EffectivenessCompleteEventReq request) {
        String processTitle = getProcessTitle(workorderInfo);
        WorkOrderContent workOrderContent = getWorkOrderContent(request.getContent(), workorderInfo);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, workOrderContent, WorkOrderEventType.EFFECTIVENESS_COMPLETE_EVENT, WorkOrderState.FINISHED, processTitle);
    }

    @Override
    void updateWorkOrderInfo(WorkorderInfo workorderInfo) {
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setState(WorkOrderState.FINISHED.getCode());
        update.setCompleteTime(LocalDateTime.now());
        update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());
        globalCommonEventHandler.setStateTagIfAutoCompleteForDa(update, workorderInfo);

        workorderInfoService.updateById(update);
    }

    public void checkParam(WorkOrderEvent<EffectivenessCompleteEventReq, Object> event) {
        Asserts.notNull(event);
        EffectivenessCompleteEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getRequestId(), "事件请求id不能为空");
        Asserts.notNull(request.getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getPrescriptionId(), "处方id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }


    private String getProcessTitle(WorkorderInfo workorderInfo) {
        //销售工单
        if (WorkOrderType.BD_REPLY.getCode().equals(workorderInfo.getType())
                && WorkOrderBusinessType.BUILD_RECORD.getCode().equals(workorderInfo.getBusinessType())) {
            return ProcessTitleConstant.BUILD_BD_COMPLETE;
        }
        //医助工单
        if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            return ProcessTitleConstant.ASSISTANT_COMPLETE;
        }
        return "";
    }

}
