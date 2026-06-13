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
import cn.strong.letao.work.order.model.request.order.BizSuspendReq;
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
@Api("工单是否挂起事件处理器")
@Component
@Slf4j
public class BizSuspendEventHandler implements WorkOrderEventHandler<BizSuspendReq, Object> {

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private WorkorderProcessService workorderProcessService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Override
    public BizSuspendReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BizSuspendReq.class);
    }

    private void checkParam(WorkOrderEvent<BizSuspendReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        BizSuspendReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getWorkOrderId(), "工单id不能为空");
        Asserts.notNull(request.getSuspendTag(), "挂起状态不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    public void handle(WorkOrderEvent<BizSuspendReq, Object> event) {
        checkParam(event);

        BizSuspendReq request = event.request();
        WorkorderInfo workorderInfo = workorderInfoService.getById(request.getWorkOrderId());
        if (Objects.isNull(workorderInfo)) {
            return;
        }

        Integer suspend = request.getSuspendTag();
        if (SuspendTagEnum.MANUAL_SUSPEND.getCode().equals(suspend) || SuspendTagEnum.AUTO_SUSPEND.getCode().equals(suspend)) {
            Asserts.isTrue(WorkOrderState.DOING.getCode().equals(workorderInfo.getState()), "非处理中的工单不允许挂起");
        }

        WorkorderInfo updateWorkorderInfo = new WorkorderInfo();
        updateWorkorderInfo.setId(request.getWorkOrderId());
        updateWorkorderInfo.setSuspendTag(request.getSuspendTag());
        workorderInfoService.updateById(updateWorkorderInfo);

        WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, request.getContent(), WorkOrderEventType.BIZ_SUSPEND_EVENT.getCode(), workorderInfo.getState(), workorderInfo.getSubState());
        workorderProcess.setProcessTitle(request.getProcessTitle());
        workorderProcessService.save(workorderProcess);
    }
}
