package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.SuspendTagEnum;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.constants.health.IsDoingInvalidEnum;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.dto.InvalidDTO;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.model.request.invalid.BizInvalidReq;
import cn.strong.letao.work.order.model.response.workorder.BizInvalidResp;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.strong.letao.work.order.constants.task.TaskConstants.MIN_LOCAL_DATE_TIME;

/**
 * 处理失效工单
 * 处理中失效不改变工单状态，修改状态标签
 * 非处理中失效，修改状态为已失效，并修改标签
 *
 * @Author: zsy
 * @Date: 2024/8/14 19:36
 */
@Api("业务失效事件处理器v2")
@Component
@Slf4j
public class BizInvalidEventV2Handler extends InvalidCommonEventHandler<BizInvalidReq, Object> {

    private static final List<Integer> IGNORE_WORK_ORDER_STATES = Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.INVALID.getCode());

    @Override
    public BizInvalidReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BizInvalidReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<BizInvalidReq, Object> event) {
        checkParam(event.request());
        List<BizInvalidResp> invalidRespList = Lists.newArrayList();
        BizInvalidReq request = event.request();

        invalidRespList = invalidWorkOrder(request);
        event.response(invalidRespList);
    }

    private List<BizInvalidResp> invalidWorkOrder(BizInvalidReq request) {
        List<InvalidDTO> invalidDtoList = request.getInvalidList();
        List<Long> workOrderIds = invalidDtoList.stream().map(InvalidDTO::getWorkOrderId).collect(Collectors.toList());
        List<WorkorderInfo> workorderInfos = workorderInfoService.getByIds(workOrderIds);
        Map<Long, InvalidDTO> invalidDTOMap = invalidDtoList.stream().collect(Collectors.toMap(InvalidDTO::getWorkOrderId, Function.identity()));
        ArrayList<WorkorderInfo> updateWorkOrders = new ArrayList<>();
        ArrayList<WorkorderProcess> workorderProcesses = new ArrayList<>();
        List<BizInvalidResp> invalidRespList = Lists.newArrayList();
        LocalDateTime now = LocalDateTime.now();
        for (WorkorderInfo info : workorderInfos) {
            if (IGNORE_WORK_ORDER_STATES.contains(info.getState())) {
                log.warn("该工单已经完成或者失效，workOrderId={}, state={}", info.getId(), info.getState());
                continue;
            }
            if (!globalCommonEventHandler.canBecomeInvalid(info)){
                log.warn("该工单已经打上自动完成标签无法失效，workOrderId={}, stateTag={}", info.getId(), info.getStateTag());
                continue;
            }
            // 组装修改工单数据和流程实体
            invalidWorkorderInfo(info, now, invalidDTOMap.get(info.getId()), request, updateWorkOrders, workorderProcesses);
            invalidRespList.add(new BizInvalidResp(info.getId(), info.getType()));
        }
        workorderInfoService.updateBatchById(updateWorkOrders);
        workorderProcessService.saveBatch(workorderProcesses);
        // 工单埋点
        eventRecordService.saveBatchEventRecord(createEventRecordReqList(updateWorkOrders, request));
        return invalidRespList;
    }

    private void checkParam(BizInvalidReq request) {
        Asserts.notNull(request, "事件参数不能为空");
        Asserts.notEmpty(request.getEventName(), "事件名称不能为空");
        Asserts.notEmpty(request.getInvalidList(), "失效列表不能为空");
        for (InvalidDTO invalidDTO : request.getInvalidList()) {
            Asserts.notNull(invalidDTO.getWorkOrderId(), "失效工单id不能为空");
        }
    }

    public List<BusinessEventRecordReq> createEventRecordReqList(List<WorkorderInfo> updateWorkOrders, BizInvalidReq request) {
        List<BusinessEventRecordReq> businessEventRecordReqs = new ArrayList<>();
        List<Long> ids = updateWorkOrders.stream().map(WorkorderInfo::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.EMPTY_LIST;
        }
        List<WorkorderInfo> infos = workorderInfoService.getByIds(ids);
        Map<Long, InvalidDTO> invalidDtoMap = request.getInvalidList().stream().collect(Collectors.toMap(InvalidDTO::getWorkOrderId, Function.identity()));
        for (WorkorderInfo workorderInfo : infos) {
            BusinessEventRecordReq businessEventRecordReq = eventRecordService.initRequestParam(workorderInfo);
            businessEventRecordReq.setEventType(BuriedPointEventType.WORK_ORDER_INVALID_EVENT.getCode());
            businessEventRecordReq.setEventTime(LocalDateTime.now());
            InvalidDTO invalidDTO = invalidDtoMap.get(workorderInfo.getId());
            WorkOrderContent workOrderContent = invalidDTO.getContent() == null ? request.getContent() : invalidDTO.getContent();
            businessEventRecordReq.setEventReason(workOrderContent.getReason());
            if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
                businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
            }
            businessEventRecordReqs.add(businessEventRecordReq);
        }
        return businessEventRecordReqs;
    }

    /**
     * 工单失效数据组装
     *
     * @param info
     * @param time
     * @param invalidDTO
     * @param request
     * @param updateWorkOrders
     * @param workorderProcessList
     * @return
     */
    private void invalidWorkorderInfo(WorkorderInfo info, LocalDateTime time, InvalidDTO invalidDTO, BizInvalidReq request,
                                      List<WorkorderInfo> updateWorkOrders, List<WorkorderProcess> workorderProcessList) {
        Integer secondState = invalidDTO.getSecondState() == null ? request.getSecondState() : invalidDTO.getSecondState();
        WorkOrderContent workOrderContent = invalidDTO.getContent() == null ? request.getContent() : invalidDTO.getContent();
        Integer eventType = invalidDTO.getEventType() == null ? request.getEventType() : invalidDTO.getEventType();
        String processTitle = invalidDTO.getProcessTitle() == null ? request.getProcessTitle() : invalidDTO.getProcessTitle();

        WorkorderInfo toUpdate = new WorkorderInfo();
        toUpdate.setId(info.getId());
        String subStateJson = globalCommonEventHandler.getSubStateJson(secondState);
        toUpdate.setSubState(subStateJson);
        // 区分处理前后失效
        toUpdate.setStateTag(StateTagEnum.INVALID_AFTER.getCode());
        if (Objects.equals(MIN_LOCAL_DATE_TIME, info.getDealTime())) {
            toUpdate.setStateTag(StateTagEnum.INVALID_BEFORE.getCode());
        }
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
        if (healthExtraInfo != null) {
            healthExtraInfo.setIsDoingInvalid(IsDoingInvalidEnum.DOING_INVALID.getCode());
        }
        toUpdate.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
        if (WorkOrderType.DA_FOLLOW.getCode().equals(info.getType()) && WorkOrderState.DOING.getCode().equals(info.getState())) {
//            toUpdate.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());
        } else {
            toUpdate.setState(WorkOrderState.INVALID.getCode());
            toUpdate.setCompleteTime(time);
            toUpdate.setDuration(Duration.between(info.getStartTime(), time).getSeconds());
            toUpdate.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());
        }
        updateWorkOrders.add(toUpdate);
        WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(info, workOrderContent, eventType, WorkOrderState.INVALID.getCode(), subStateJson);
        workorderProcess.setProcessTitle(processTitle == null ? ProcessTitleConstant.ASSISTANT_COMMON_CONDITION_INVALID : processTitle);
        workorderProcessList.add(workorderProcess);
    }


}