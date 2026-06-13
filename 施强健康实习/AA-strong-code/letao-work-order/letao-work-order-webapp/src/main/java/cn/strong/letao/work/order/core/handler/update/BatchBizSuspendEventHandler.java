package cn.strong.letao.work.order.core.handler.update;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.SuspendTagEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.order.BatchBizSuspendReq;
import cn.strong.letao.work.order.model.request.order.BizSuspendReq;
import cn.strong.letao.work.order.model.response.workorder.BizSuspendResp;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author Mars
 * @date 2024/6/24 10:41
 */
@Api("批量工单是否挂起事件处理器")
@Component
@Slf4j
public class BatchBizSuspendEventHandler implements WorkOrderEventHandler<BatchBizSuspendReq, Object> {

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private WorkorderProcessService workorderProcessService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public BatchBizSuspendReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BatchBizSuspendReq.class);
    }

    private void checkParam(WorkOrderEvent<BatchBizSuspendReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        BatchBizSuspendReq request = event.request();
        Asserts.notNull(request, "事件参数不能为空");
        Asserts.notEmpty(request.getEventName(), "事件名称不能为空");
        Asserts.notEmpty(request.getSuspendReqList(), "挂起工单列表不能为空");
        for (BizSuspendReq bizSuspendReq : request.getSuspendReqList()) {
            Asserts.notNull(bizSuspendReq.getWorkOrderId(), "挂起工单id不能为空");
            if (Objects.isNull(request.getSuspendTag())) {
                Asserts.notNull(bizSuspendReq.getSuspendTag(), "工单挂起标签不能为空");
            }
            if (Objects.isNull(request.getContent())) {
                Asserts.notNull(bizSuspendReq.getContent(), "工单内容不能为空");
            }
        }
    }

    @Override
    public void handle(WorkOrderEvent<BatchBizSuspendReq, Object> event) {
        checkParam(event);

        List<BizSuspendResp> suspendRespList = Lists.newArrayList();

        BatchBizSuspendReq request = event.request();
        List<BizSuspendReq> suspendReqList = request.getSuspendReqList();
        for (BizSuspendReq bizSuspendReq : suspendReqList) {
            BizSuspendResp bizSuspendResp = suspendWorkOrder(bizSuspendReq, request);
            if (Objects.nonNull(bizSuspendResp)) {
                suspendRespList.add(bizSuspendResp);
            }
        }
        event.response(suspendRespList);
    }

    private BizSuspendResp suspendWorkOrder(BizSuspendReq bizSuspendReq, BatchBizSuspendReq request) {
        Long workOrderId = bizSuspendReq.getWorkOrderId();
        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        if (Objects.isNull(workorderInfo)) {
            return null;
        }

        Integer suspend = request.getSuspendTag();
        if (SuspendTagEnum.MANUAL_SUSPEND.getCode().equals(suspend) || SuspendTagEnum.AUTO_SUSPEND.getCode().equals(suspend)) {
            if (!WorkOrderState.DOING.getCode().equals(workorderInfo.getState())) {
                return null;
            }
        }
        String processTitle = bizSuspendReq.getProcessTitle() == null ? request.getProcessTitle() : bizSuspendReq.getProcessTitle();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            WorkorderInfo updateWorkorderInfo = new WorkorderInfo();
            updateWorkorderInfo.setId(workOrderId);
            updateWorkorderInfo.setSuspendTag(request.getSuspendTag());
            workorderInfoService.updateById(updateWorkorderInfo);

            WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, request.getContent(), WorkOrderEventType.BIZ_SUSPEND_EVENT.getCode(), workorderInfo.getState(), workorderInfo.getSubState());
            workorderProcess.setProcessTitle(processTitle);
            workorderProcessService.save(workorderProcess);
        });

        BizSuspendResp bizSuspendResp = new BizSuspendResp();
        bizSuspendResp.setWorkOrderId(workOrderId);
        bizSuspendResp.setType(workorderInfo.getType());
        return bizSuspendResp;

    }
}
