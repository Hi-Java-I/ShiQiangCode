package cn.strong.letao.work.order.core.distributeEventHandler;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.dto.DistributeRollbackDTO;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.distribute.DistributeRollbackReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Mars
 * @date 2023/11/4 16:18
 */
@Api("回滚工单到分配池事件处理器")
@Component
@Slf4j
public class DistributeRollbackEventHandler implements WorkOrderEventHandler<DistributeRollbackReq, Object> {

    private static final List<Integer> AUTO_COMPLETE_STATE_TAG_LIST = Arrays.asList(StateTagEnum.AUTO_COMPLETE.getCode(), StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode());
    private static final List<Integer> AUTO_INVALID_STATE_TAG_LIST = Arrays.asList(StateTagEnum.INVALID_BEFORE.getCode(), StateTagEnum.INVALID_AFTER.getCode());
    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Resource
    private WorkorderProcessService workorderProcessService;

    @Resource
    private EventRecordService eventRecordService;

    @Override
    public DistributeRollbackReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DistributeRollbackReq.class);
    }

    public void checkParam(WorkOrderEvent<DistributeRollbackReq, Object> event) {
        Asserts.notNull(event);
        DistributeRollbackReq request = event.request();
        Asserts.notNull(request);
        Asserts.notEmpty(request.getDistributeRollbackList(), "要回滚到分配池的工单参数列表不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    public void handle(WorkOrderEvent<DistributeRollbackReq, Object> event) {
        checkParam(event);
        DistributeRollbackReq request = event.request();
        List<DistributeRollbackDTO> distributeRollbackList = request.getDistributeRollbackList();
        supplementContent(request.getContent(), distributeRollbackList);

        List<WorkorderInfo> updateWorkOrderInfoList = Lists.newArrayList();
        List<WorkorderInfo> dbWorkOrderInfoList = Lists.newArrayList();
        boolean hasForceRollback = BooleanUtil.isTrue(request.getHasForceRollback());

        for (DistributeRollbackDTO distributeRollbackDTO : distributeRollbackList) {
            Asserts.notNull(distributeRollbackDTO.getWorkOrderId(), "工单id不能为空");
            Asserts.notNull(distributeRollbackDTO.getAllocateTag(), "工单分配标签不能为空");
            Asserts.notNull(distributeRollbackDTO.getContent(), "工单日志内容不能为空");
            Long workOrderId = distributeRollbackDTO.getWorkOrderId();
            WorkorderInfo dbWorkOrderInfo = workorderInfoService.getById(workOrderId);
            if (Objects.isNull(dbWorkOrderInfo)) {
                log.error("distributeRollbackEvent handle工单不存在, workOrderId={}", workOrderId);
                continue;
            }
            if (!canRollback(dbWorkOrderInfo, hasForceRollback)) {
                continue;
            }

            WorkorderInfo updateWorkOrderInfo = new WorkorderInfo();
            updateWorkOrderInfo.setId(workOrderId);
            updateWorkOrderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
            updateWorkOrderInfo.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());
            completeWorkOrderIfAutoComplete(distributeRollbackDTO, dbWorkOrderInfo, updateWorkOrderInfo);
            invalidWorkOrderIfAutoInvalid(distributeRollbackDTO, dbWorkOrderInfo, updateWorkOrderInfo);
            setAllocateTag(updateWorkOrderInfo, dbWorkOrderInfo, distributeRollbackDTO.getAllocateTag());
            updateWorkOrderInfoList.add(updateWorkOrderInfo);
            dbWorkOrderInfoList.add(dbWorkOrderInfo);
        }

        if (CollectionUtils.isEmpty(updateWorkOrderInfoList)) {
            log.error("distributeRollbackEvent handle没有要更新的工单列表");
            return;
        }

        workorderInfoService.updateBatchById(updateWorkOrderInfoList);
        Map<Long, WorkOrderContent> workOrderContentMap = CollectionUtils.toMap(distributeRollbackList, DistributeRollbackDTO::getWorkOrderId, DistributeRollbackDTO::getContent);
        saveWorkOrderProcess(dbWorkOrderInfoList, workOrderContentMap);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(dbWorkOrderInfoList, distributeRollbackList));
    }

    private static void supplementContent(WorkOrderContent content, List<DistributeRollbackDTO> distributeRollbackList) {
        distributeRollbackList.stream()
                .filter(distributeRollbackDTO -> Objects.isNull(distributeRollbackDTO.getContent()))
                .forEach(distributeRollbackDTO -> distributeRollbackDTO.setContent(content));
    }

    private static boolean canRollback(WorkorderInfo dbWorkOrderInfo, boolean hasForceRollback) {
        if (hasForceRollback) {
            return true;
        }
        Integer suspend = dbWorkOrderInfo.getSuspendTag();
        if (SuspendTagEnum.MANUAL_SUSPEND.getCode().equals(suspend) || SuspendTagEnum.AUTO_SUSPEND.getCode().equals(suspend)) {
            log.warn("canRollback 工单是挂起状态，不做回滚操作, workOrderId={}", dbWorkOrderInfo.getId());
            return false;
        }
        return true;
    }

    private void completeWorkOrderIfAutoComplete(DistributeRollbackDTO distributeRollbackDTO, WorkorderInfo dbWorkOrderInfo, WorkorderInfo updateWorkOrderInfo) {
        if (AUTO_COMPLETE_STATE_TAG_LIST.contains(dbWorkOrderInfo.getStateTag())) {
            updateWorkOrderInfo.setState(WorkOrderState.FINISHED.getCode());
            updateWorkOrderInfo.setSubState(globalCommonEventHandler.getSubStateJson(SecondStateEnum.ROLLBACK_AUTO_COMPLETE.getCode()));
            updateWorkOrderInfo.setCompleteTime(LocalDateTime.now());
            updateWorkOrderInfo.setDuration(Duration.between(dbWorkOrderInfo.getStartTime(), LocalDateTime.now()).getSeconds());

            globalCommonEventHandler.setStateTagWithHasWorkRecord(updateWorkOrderInfo);

            WorkOrderContent content = new WorkOrderContent();
            content.setOperateTime(new Date());
            content.setOperateAccount("系统");
            content.setOperateAction(OperateActionEnum.TO_BE_ALLOCATE_AUTO_COMPLETE_WITH_ROLLBACK.getCode());
            content.setProcessorName("--");
            if (StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode().equals(updateWorkOrderInfo.getStateTag())) {
                content.setDetail("工单回滚达成自动完成条件，健管工作有痕迹");
            } else {
                content.setDetail("工单回滚达成自动完成条件，健管工作无痕迹");
            }
            distributeRollbackDTO.setContent(content);
        }
    }

    private void invalidWorkOrderIfAutoInvalid(DistributeRollbackDTO distributeRollbackDTO, WorkorderInfo dbWorkOrderInfo, WorkorderInfo updateWorkOrderInfo) {
        if (AUTO_INVALID_STATE_TAG_LIST.contains(dbWorkOrderInfo.getStateTag())) {
            updateWorkOrderInfo.setState(WorkOrderState.INVALID.getCode());
            updateWorkOrderInfo.setSubState(globalCommonEventHandler.getSubStateJson(SecondStateEnum.ROLLBACK_AUTO_INVALID.getCode()));
            updateWorkOrderInfo.setCompleteTime(LocalDateTime.now());
            updateWorkOrderInfo.setDuration(Duration.between(dbWorkOrderInfo.getStartTime(), LocalDateTime.now()).getSeconds());

            WorkOrderContent content = new WorkOrderContent();
            content.setOperateTime(new Date());
            content.setOperateAccount("系统");
            content.setOperateAction(OperateActionEnum.INVALID.getCode());
            content.setProcessorName("--");
            content.setReason(distributeRollbackDTO.getContent().getReason());
            if (StateTagEnum.INVALID_AFTER.getCode().equals(updateWorkOrderInfo.getStateTag())) {
                content.setDetail("健管处理后，工单回滚达成自动失效条件");
            } else {
                content.setDetail("健管未处理，工单回滚达成自动失效条件");
            }
            distributeRollbackDTO.setContent(content);
        }
    }

    private void saveWorkOrderProcess(List<WorkorderInfo> dbWorkOrderInfoList, Map<Long, WorkOrderContent> workOrderContentMap) {
        List<WorkorderProcess> workOrderProcessList = Lists.newArrayListWithCapacity(dbWorkOrderInfoList.size());
        for (WorkorderInfo workorderInfo : dbWorkOrderInfoList) {
            WorkOrderContent workOrderContent = workOrderContentMap.get(workorderInfo.getId());
            WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo,
                    workOrderContent, WorkOrderEventType.DISTRIBUTE_ROLLBACK_EVENT.getCode(), WorkOrderState.TO_BE_ALLOCATE.getCode(), workorderInfo.getSubState());
            workOrderProcessList.add(workorderProcess);
        }

        workorderProcessService.saveBatch(workOrderProcessList);
    }

    private void setAllocateTag(WorkorderInfo updateWorkOrderInfo, WorkorderInfo dbWorkOrderInfo, Integer allocateTag) {
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(dbWorkOrderInfo.getExtraInfo(), HealthExtraInfo.class);
        healthExtraInfo.setAllocateTag(allocateTag);
        updateWorkOrderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
    }

    private List<BusinessEventRecordReq> createBusinessEventRecordReqList(List<WorkorderInfo> workorderInfos, List<DistributeRollbackDTO> distributeRollbackList) {
        List<BusinessEventRecordReq> businessEventRecordReqs = new ArrayList<>();
        List<Long> ids = CollectionUtils.convertToList(workorderInfos, WorkorderInfo::getId);
        Map<Long, DistributeRollbackDTO> map = distributeRollbackList.stream().collect(Collectors.toMap(DistributeRollbackDTO::getWorkOrderId, Function.identity()));
        List<WorkorderInfo> infos = workorderInfoService.getByIds(ids);
        for (WorkorderInfo workorderInfo : infos) {
            BusinessEventRecordReq businessEventRecordReq = eventRecordService.initRequestParam(workorderInfo);
            businessEventRecordReq.setEventType(BuriedPointEventType.WORK_ORDER_ROLLBACK.getCode());
            businessEventRecordReq.setEventTime(LocalDateTime.now());
            DistributeRollbackDTO distributeRollbackDTO = map.get(workorderInfo.getId());
            if (Objects.nonNull(distributeRollbackDTO)) {
                businessEventRecordReq.setEventReason(distributeRollbackDTO.getContent().getReason());
            }
            if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
                businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
            }
            businessEventRecordReqs.add(businessEventRecordReq);
        }
        return businessEventRecordReqs;
    }

}
