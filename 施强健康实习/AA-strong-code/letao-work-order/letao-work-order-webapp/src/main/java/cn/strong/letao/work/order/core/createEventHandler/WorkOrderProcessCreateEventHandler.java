package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author Mars
 * @date 2024/6/24 10:41
 */
@Api("工单日志创建事件处理器")
@Component
@Slf4j
public class WorkOrderProcessCreateEventHandler implements WorkOrderEventHandler<WorkOrderProcessCreateEventReq, Object> {

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private WorkorderProcessService workorderProcessService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Override
    public WorkOrderProcessCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, WorkOrderProcessCreateEventReq.class);
    }

    private void checkParam(WorkOrderEvent<WorkOrderProcessCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        WorkOrderProcessCreateEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getProcessTitle(), "工单流程日志不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    public void handle(WorkOrderEvent<WorkOrderProcessCreateEventReq, Object> event) {
        checkParam(event);

        WorkOrderProcessCreateEventReq request = event.request();
        WorkorderInfo workorderInfo = workorderInfoService.getById(request.getWorkOrderId());
        if (Objects.isNull(workorderInfo)) {
            return;
        }

        WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, request.getContent(), WorkOrderEventType.WORK_ORDER_PROCESS_CREATE_EVENT.getCode(), workorderInfo.getState(), workorderInfo.getSubState());
        workorderProcess.setProcessTitle(request.getProcessTitle());
        workorderProcessService.save(workorderProcess);
    }
}
