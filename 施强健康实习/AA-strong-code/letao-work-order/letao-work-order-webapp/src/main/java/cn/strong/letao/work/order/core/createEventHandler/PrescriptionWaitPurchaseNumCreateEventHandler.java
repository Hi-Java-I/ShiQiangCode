package cn.strong.letao.work.order.core.createEventHandler;


import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.PrescriptionWaitPurchaseNumCreateEventReq;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Api("处方待购数提醒工单创建")
@Component
@Slf4j
public class PrescriptionWaitPurchaseNumCreateEventHandler extends CreateEventHandler<PrescriptionWaitPurchaseNumCreateEventReq, Object>{

    private static final String WORK_ORDER_CONTENT = "您所服务的医生名下目前有%s个处方未完成购买，请及时联系患者购买，处方有效时间72小时。";

    private static final String TITLE = "处方待购数提醒";


    @Override
    public PrescriptionWaitPurchaseNumCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, PrescriptionWaitPurchaseNumCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<PrescriptionWaitPurchaseNumCreateEventReq, Object> event) {
        checkParam(event);
        distributedLockUtil.run(() -> doHandle(event), WorkOrderEventConst.PRESCRIPTION_WAIT_PURCHASE_NUM_CREATE_EVENT + ":" + event.request().getBdUcId());
    }

    private void doHandle(WorkOrderEvent<PrescriptionWaitPurchaseNumCreateEventReq, Object> event) {
        PrescriptionWaitPurchaseNumCreateEventReq request = event.request();
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            //生成工单
            WorkorderInfo workorderInfo = WorkOrderUtils.createEmptyWorkOrder(0L, WorkOrderType.BD_REPLY.getCode(), request.getSource(), WorkOrderBusinessType.PRESCRIPTION_WAIT_PURCHASE_NUM.getCode());
            workorderInfo.setBelongUserId(request.getBdUcId());
            workorderInfo.setTitle(TITLE);
            workorderInfo.setPriority(request.getPriority());
            workorderInfo.setState(WorkOrderState.PENDING.getCode());
            workorderInfo.setStartTime(LocalDateTime.now());
            HealthExtraInfo extraInfo = request.getExtraInfo();
            extraInfo.setWorkOrderTask(String.format(WORK_ORDER_CONTENT, request.getNum()));
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(extraInfo));
            workorderInfoService.save(workorderInfo);
            // 保存工单流程
            saveWorkOrderProcess(workorderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.PRESCRIPTION_WAIT_PURCHASE_NUM_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
            // 触发埋点事件
            savePointEvent(workorderInfo, request.getReason());
            event.response(workorderInfo.getId());
        });
    }

    @Override
    public void saveWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                                     WorkOrderEventType eventType, WorkOrderState eventState) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(eventState.getCode());
        process.setProcessTitle(info.getTitle());
        process.setUserInfo("{}");
        process.setContent(JsonUtils.toJSONString(content));
        process.setSubState(info.getSubState());
        process.setProcessTitle("BD所服务的医生名下有处方未完成购买，生成BD工单");
        workorderProcessService.save(process);
    }

    private void checkParam(WorkOrderEvent<PrescriptionWaitPurchaseNumCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        PrescriptionWaitPurchaseNumCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "处方待购数提醒工单参数不能为空");
        Asserts.notNull(request.getBdUcId(), "bdUcId不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "处方待购数提醒工单创建已经处理过了");
    }
}
