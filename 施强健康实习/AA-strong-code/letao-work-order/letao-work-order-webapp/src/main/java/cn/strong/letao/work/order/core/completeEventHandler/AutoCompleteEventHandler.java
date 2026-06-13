package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.AutoCompleteEventReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @author Mars
 * @date 2024/2/4 9:53
 */
@Api("自动完成事件处理器")
@Component
@Slf4j
public class AutoCompleteEventHandler extends BaseCompleteEventHandler<AutoCompleteEventReq, Boolean> {

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private WorkorderProcessService workorderProcessService;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Resource
    private EventRecordService eventRecordService;

    // 失效标签
    private static final List<Integer> INVALID_STATUS_TAG_LIST = Arrays.asList(StateTagEnum.INVALID_BEFORE.getCode(), StateTagEnum.INVALID_AFTER.getCode());

    @Override
    public AutoCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, AutoCompleteEventReq.class);
    }

    private void checkParam(WorkOrderEvent<AutoCompleteEventReq, Boolean> event) {
        Asserts.notNull(event);
        AutoCompleteEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getRequestId(), "事件请求id不能为空");
        Asserts.notNull(request.getWorkOrderId(), "工单id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<AutoCompleteEventReq, Boolean> event) {
        checkParam(event);
        AutoCompleteEventReq request = event.request();

        Long workOrderId = request.getWorkOrderId();
        WorkorderInfo workOrderInfo = workorderInfoService.getById(request.getWorkOrderId());
        Asserts.notNull(workOrderInfo, "未找到工单，workOrderId=" + workOrderId);
        if (!WorkOrderType.DA_FOLLOW.getCode().equals(workOrderInfo.getType())) {
            log.warn("该工单不是健管工单，不能自动完成，workOrderId={}, type={}", workOrderId, workOrderInfo.getType());
            event.response(Boolean.FALSE);
            return;
        }
        Integer stateTag = workOrderInfo.getStateTag();
        if (StateTagEnum.AUTO_COMPLETE.equals(stateTag) || StateTagEnum.DA_COMPLETE.equals(stateTag)) {
            log.warn("该工单已经标记为自动完成或健管完成，workOrderId={}, stateTag={}", workOrderId, stateTag);
            event.response(Boolean.FALSE);
            return;
        }

        if (INVALID_STATUS_TAG_LIST.contains(stateTag)) {
            log.warn("该工单已经标记为已失效，无法自动完成，workOrderId={}, stateTag={}", workOrderId, stateTag);
            event.response(Boolean.FALSE);
            return;
        }

        // 如果未分配，则更新为已完成-自动完成；否则更新为自动完成
        updateWorkOrderInfo(workOrderInfo);

        // 保存工单流程
        saveWorkOrderProcess(workOrderInfo, request.getReason());
        eventRecordService.saveEventRecord(workOrderInfo, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, request.getReason());
        event.response(Boolean.TRUE);
    }

    @Override
    void updateWorkOrderInfo(WorkorderInfo workOrderInfo) {
        WorkorderInfo updateInfo = new WorkorderInfo();
        updateInfo.setId(workOrderInfo.getId());
        updateInfo.setState(WorkOrderState.FINISHED.getCode());
        globalCommonEventHandler.setStateTagIfAutoCompleteForDa(updateInfo, workOrderInfo);

        workorderInfoService.updateById(updateInfo);
    }

    private void saveWorkOrderProcess(WorkorderInfo workOrderInfo, String reason) {
        WorkOrderContent workOrderContent = new WorkOrderContent();
        workOrderContent.setReason(reason);
        globalCommonEventHandler.setContentIfAutoCompleteForDaFollow(workOrderContent, workOrderInfo, workOrderInfo.getState());
        WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workOrderInfo, workOrderContent, WorkOrderEventType.AUTO_COMPLETE_EVENT.getCode(),
                workOrderInfo.getState(), globalCommonEventHandler.getSubStateJson(workOrderInfo.getSubStateSecondState()));
        workorderProcessService.save(workorderProcess);
    }

}
