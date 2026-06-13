package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.BatchDaFollowCreateEventReq;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Api("填写诊断及复诊日期健管工单批量创建")
@Component
@Slf4j
public class SupplementMedicalRecordDaBatchCreateEventHandler extends CreateEventHandler<BatchDaFollowCreateEventReq, Object> {

    @Override
    public BatchDaFollowCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BatchDaFollowCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<BatchDaFollowCreateEventReq, Object> event) {
        checkParam(event);

        BatchDaFollowCreateEventReq request = event.request();

        List<DaFollowCreateEventReq> daFollowCreateEventReqList = request.getDaFollowCreateEventReqList();

        for (DaFollowCreateEventReq daFollowCreateEventReq : daFollowCreateEventReqList) {
            supplyRequest(daFollowCreateEventReq, request);

            try {
                doHandle(daFollowCreateEventReq);
            } catch (Exception e) {
                log.error("填写诊断及复诊日期健管工单创建出现异常, daFollowCreateEventReq={}, msg={}", daFollowCreateEventReq, e.getMessage(), e);
            }
        }
    }

    private void supplyRequest(DaFollowCreateEventReq daFollowCreateEventReq, BatchDaFollowCreateEventReq request) {
        if (Objects.isNull(daFollowCreateEventReq.getRequestId())) {
            daFollowCreateEventReq.setRequestId(request.getRequestId());
        }
        if (Objects.isNull(daFollowCreateEventReq.getPriority())) {
            daFollowCreateEventReq.setPriority(request.getPriority());
        }
        if (Objects.isNull(daFollowCreateEventReq.getSource())) {
            daFollowCreateEventReq.setSource(request.getSource());
        }
        if (Objects.isNull(daFollowCreateEventReq.getTitle())) {
            daFollowCreateEventReq.setTitle(request.getTitle());
        }
        if (Objects.isNull(daFollowCreateEventReq.getContent())) {
            daFollowCreateEventReq.setContent(request.getContent());
        }
        if (Objects.isNull(daFollowCreateEventReq.getProcessTitle())) {
            daFollowCreateEventReq.setProcessTitle(request.getProcessTitle());
        }
    }

    private void doHandle(DaFollowCreateEventReq request) {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            //生成工单
            WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode(), request.getSource(), request.getTitle(),
                    request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
            // 保存工单流程
            saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(request.getContent()),
                    WorkOrderEventType.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
            // 触发埋点事件
            savePointEvent(workOrderInfo, request.getReason());
        });
    }

    private void checkParam(WorkOrderEvent<BatchDaFollowCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        BatchDaFollowCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "填写诊断及复诊日期参数不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "填写诊断及复诊日期创建已经处理过了");
    }
}
