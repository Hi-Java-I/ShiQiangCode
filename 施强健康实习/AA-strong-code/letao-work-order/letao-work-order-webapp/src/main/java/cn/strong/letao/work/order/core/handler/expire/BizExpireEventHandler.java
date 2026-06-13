package cn.strong.letao.work.order.core.handler.expire;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.order.BizExpireReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author Mars
 * @date 2024/6/24 10:41
 */
@Api("工单过期事件处理器")
@Component
@Slf4j
public class BizExpireEventHandler implements WorkOrderEventHandler<BizExpireReq, Object> {

    private static final List<Integer> IGNORE_WORK_ORDER_STATES = Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.INVALID.getCode(), WorkOrderState.EXPIRED.getCode());

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private WorkorderProcessService workorderProcessService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public BizExpireReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BizExpireReq.class);
    }

    private void checkParam(WorkOrderEvent<BizExpireReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        BizExpireReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getWorkOrderId(), "工单id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    public void handle(WorkOrderEvent<BizExpireReq, Object> event) {
        checkParam(event);

        BizExpireReq request = event.request();
        WorkorderInfo workorderInfo = workorderInfoService.getById(request.getWorkOrderId());
        if (Objects.isNull(workorderInfo)) {
            return;
        }

        Set<Integer> whiteStates = request.getWhiteStates();
        if (CollectionUtils.isNotEmpty(whiteStates) && !whiteStates.contains(workorderInfo.getState())) {
            return;
        }

        if (IGNORE_WORK_ORDER_STATES.contains(workorderInfo.getState())) {
            return;
        }

        WorkorderInfo updateWorkorderInfo = new WorkorderInfo();
        updateWorkorderInfo.setId(request.getWorkOrderId());
        updateWorkorderInfo.setState(WorkOrderState.EXPIRED.getCode());
        workorderInfoService.updateById(updateWorkorderInfo);

        WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, request.getContent(), WorkOrderEventType.BIZ_EXPIRE_EVENT.getCode(), workorderInfo.getState(), workorderInfo.getSubState());
        workorderProcess.setProcessTitle(StringUtils.defaultString(request.getProcessTitle(), ProcessTitleConstant.BIZ_EXPIRE));
        workorderProcessService.save(workorderProcess);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_EXPIRE_EVENT, request.getReason());
    }
}
