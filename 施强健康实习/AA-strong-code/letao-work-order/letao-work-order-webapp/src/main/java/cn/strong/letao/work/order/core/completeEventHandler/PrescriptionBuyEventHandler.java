package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.complete.PrescriptionBuyEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Api("患者购买处方事件")
@Component
public class PrescriptionBuyEventHandler implements WorkOrderEventHandler<PrescriptionBuyEventReq, Object> {

    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public PrescriptionBuyEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, PrescriptionBuyEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<PrescriptionBuyEventReq, Object> event) {
        checkParam(event);
        //查询工单信息-待处理/处理中
        WorkorderInfo workorderInfo = workorderInfoService.
                queryToBePayByPrescriptionId(event.request().getPrescriptionId(), WorkOrderType.AGENT.getCode(), getPendingState());
        if (workorderInfo == null) {
            return;
        }
        WorkOrderState state = WorkOrderState.FINISHED;
        //更新工单信息
        updateWorkOrderInfo(workorderInfo, state.getCode());
        //工单处理过程
        saveWorkOrderProcess(workorderInfo, event.request(), state);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, event.request().getReason());
        //完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workorderInfo, MsgStatusEnum.FINISHED.getCode());
        //失效是否沟通通知
        if(WorkOrderState.INVALID.getCode().equals(state.getCode())){
            globalCommonEventHandler.bdWorkOrderInvalidNotice(Collections.singletonList(workorderInfo));
        }

        if (WorkOrderState.FINISHED.getCode().equals(state.getCode())) {
            globalCommonEventHandler.completeRelatedTodoTask(workorderInfo);
        } else if (WorkOrderState.INVALID.getCode().equals(state.getCode())) {
            globalCommonEventHandler.invalidRelatedTodoTask(workorderInfo);
        }

    }

    private void saveWorkOrderProcess(WorkorderInfo workorderInfo, PrescriptionBuyEventReq request, WorkOrderState state) {
        //工单处理过程
        String processTitle = getProcessTitle(workorderInfo);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, request.getContent(), WorkOrderEventType.PRESCRIPTION_BUY_EVENT, state, processTitle);
    }


    private String getProcessTitle(WorkorderInfo workorderInfo) {
        if (WorkOrderState.FINISHED.getCode().equals(workorderInfo.getState())) {
            return ProcessTitleConstant.TO_BE_PAY_ASSISTANT_COMPLETE;
        }
        if (WorkOrderState.INVALID.getCode().equals(workorderInfo.getState())) {
            HealthExtraInfo extraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            return String.format(ProcessTitleConstant.BD_NOT_DEAL_CONDITION_INVALID, extraInfo.getUcBDName());
        }
        return "";
    }

    private void updateWorkOrderInfo(WorkorderInfo workorderInfo, Integer state) {
        workorderInfo.setState(state);
        if (WorkOrderState.INVALID.getCode().equals(state)) {
            workorderInfo.setSubState(globalCommonEventHandler.getSubStateJson(SecondStateEnum.CONDITION_INVALID.getCode()));
        }

        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setCompleteTime(LocalDateTime.now());
        update.setState(state);
        update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());
        if (WorkOrderState.INVALID.getCode().equals(state)) {
            update.setSubState(workorderInfo.getSubState());
        }

        workorderInfoService.updateById(update);
    }

    private void checkParam(WorkOrderEvent<PrescriptionBuyEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        PrescriptionBuyEventReq request = event.request();
        Asserts.notNull(request, "事情request不能为空");
        Asserts.notNull(request.getPrescriptionId(), "处方id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    /**
     * 待处理/处理中
     */
    private Set<Integer> getPendingState() {
        Set<Integer> stateList = new HashSet<>();
        stateList.add(WorkOrderState.PENDING.getCode());
        stateList.add(WorkOrderState.DOING.getCode());
        return stateList;
    }
}
