package cn.strong.letao.work.order.core.distributeEventHandler;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.OperateActionEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.dto.DistributeSaveDTO;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.distribute.DistributeSaveReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.strong.letao.work.order.constants.task.TaskConstants.MIN_LOCAL_DATE_TIME;

/**
 * @author Mars
 * @date 2023/11/4 16:18
 */
@Api("分配结果保存事件处理器")
@Component
@Slf4j
public class DistributeSaveEventHandler implements WorkOrderEventHandler<DistributeSaveReq, Object> {
    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private WorkorderProcessService workorderProcessService;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public DistributeSaveReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DistributeSaveReq.class);
    }

    public void checkParam(WorkOrderEvent<DistributeSaveReq, Object> event) {
        Asserts.notNull(event);
        DistributeSaveReq request = event.request();
        Asserts.notNull(request);
        Asserts.notEmpty(request.getDistributeSaveList(), "分配结果不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    public void handle(WorkOrderEvent<DistributeSaveReq, Object> event) {
        checkParam(event);
        List<DistributeSaveDTO> distributeSaveList = event.request().getDistributeSaveList();
        LocalDateTime distributeTime = LocalDateTime.now();
        List<Long> transmitWorkOrderIds = distributeSaveList.stream()
                .filter(e -> BooleanUtil.isTrue(e.getHasTransmit()))
                .map(DistributeSaveDTO::getWorkOrderId)
                .collect(Collectors.toList());
        List<WorkorderInfo> workOrderInfoList = updateWorkOrderInfoList(distributeSaveList, distributeTime, transmitWorkOrderIds);
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }
        saveWorkOrderProcess(workOrderInfoList, transmitWorkOrderIds);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workOrderInfoList));
        event.response(distributeTime);
    }

    @NotNull
    private List<WorkorderInfo> updateWorkOrderInfoList(List<DistributeSaveDTO> distributeSaveList, LocalDateTime distributeTime, List<Long> transmitWorkOrderIds) {
        List<WorkorderInfo> updateWorkOrderInfoList = Lists.newArrayList();
        List<WorkorderInfo> dbWorkOrderInfoList = Lists.newArrayList();

        for (DistributeSaveDTO distributeSaveDTO : distributeSaveList) {
            Asserts.notNull(distributeSaveDTO.getWorkOrderId(), "工单id不能为空");
            Asserts.notBlank(distributeSaveDTO.getBelongUserErpSn(), "工单所属用户的ERP员工号不能为空");
            Asserts.notNull(distributeSaveDTO.getBelongUserId(), "工单所属用户ID不能为空");
            Asserts.notBlank(distributeSaveDTO.getBelongUserName(), "工单所属用户姓名不能为空");
            WorkorderInfo updateWorkOrderInfo = new WorkorderInfo();
            Long workOrderId = distributeSaveDTO.getWorkOrderId();
            WorkorderInfo dbWorkOrderInfo = workorderInfoService.getById(workOrderId);
            if (Objects.isNull(dbWorkOrderInfo)) {
                log.error("updateWorkOrderInfoList工单不存在, workOrderId={}", workOrderId);
                continue;
            }
            if (!WorkOrderState.TO_BE_ALLOCATE.getCode().equals(dbWorkOrderInfo.getState())) {
                log.error("updateWorkOrderInfoList工单状态不是待分配, workOrderId={}, state={}", workOrderId, dbWorkOrderInfo.getState());
                continue;
            }
            updateWorkOrderInfo.setId(workOrderId);
            updateWorkOrderInfo.setParentId(dbWorkOrderInfo.getParentId());
            updateWorkOrderInfo.setBelongUserId(distributeSaveDTO.getBelongUserId());
            updateWorkOrderInfo.setState(WorkOrderState.PENDING.getCode());
            updateWorkOrderInfo.setStartTime(distributeTime);
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(dbWorkOrderInfo.getExtraInfo(), HealthExtraInfo.class);
            healthExtraInfo.setAcceptorName(distributeSaveDTO.getBelongUserName());
            healthExtraInfo.setErpSn(distributeSaveDTO.getBelongUserErpSn());
            updateWorkOrderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
            if (!transmitWorkOrderIds.contains(workOrderId)) {
                updateWorkOrderInfo.setAllocatedNum(dbWorkOrderInfo.getAllocatedNum() + 1);
            }
            // 将分配标签清除
            removeAllocateTagAndTransferFlag(updateWorkOrderInfo);
            updateWorkOrderInfoList.add(updateWorkOrderInfo);
            dbWorkOrderInfo.setExtraInfo(updateWorkOrderInfo.getExtraInfo()); // 后面保存处理过程需要用到
            dbWorkOrderInfoList.add(dbWorkOrderInfo);
        }
        if (CollectionUtils.isNotEmpty(updateWorkOrderInfoList)) {
            workorderInfoService.updateBatchById(updateWorkOrderInfoList);
        }

        return dbWorkOrderInfoList;
    }

    private void removeAllocateTagAndTransferFlag(WorkorderInfo updateWorkOrderInfo) {
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(updateWorkOrderInfo.getExtraInfo(), HealthExtraInfo.class);
        if (Objects.isNull(healthExtraInfo)) {
            return;
        }
        healthExtraInfo.setAllocateTag(null);
        healthExtraInfo.setTransferFlag(0);
        updateWorkOrderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
    }

    private void saveWorkOrderProcess(Collection<WorkorderInfo> allocatedWorkOrderInfoList, List<Long> transmitWorkOrderIds) {
        Set<Long> parentIdSet = getParentWorkOrderIdSet(allocatedWorkOrderInfoList);
        // 查询工单-处理流程待处理
        Map<Long, String> workOrderProcessMap = getWorkOrderProcessList(parentIdSet);
        List<WorkorderProcess> workOrderProcessList = new ArrayList<>();
        for (WorkorderInfo workorderInfo : allocatedWorkOrderInfoList) {
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            boolean hasTransmit = transmitWorkOrderIds.contains(workorderInfo.getId());
            WorkOrderContent workOrderContent = getWorkOrderProcessContent(workOrderProcessMap, workorderInfo.getParentId(), healthExtraInfo, hasTransmit);
            WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo,
                    workOrderContent, WorkOrderEventType.DISTRIBUTE_SAVE_EVENT.getCode(), WorkOrderState.PENDING.getCode(), null);
            workorderProcess.setProcessTitle(String.format(ProcessTitleConstant.DISTRIBUTE, healthExtraInfo.getUcBDName()));
            workOrderProcessList.add(workorderProcess);
        }
        workorderProcessService.saveBatch(workOrderProcessList);
    }

    private Set<Long> getParentWorkOrderIdSet(Collection<WorkorderInfo> allocatedList) {
        Set<Long> parentIdSet = new HashSet<>();
        for (WorkorderInfo workorderInfo : allocatedList) {
            if (workorderInfo.getParentId() != 0) {
                parentIdSet.add(workorderInfo.getParentId());
            }
        }
        return parentIdSet;
    }

    /**
     * 查询销售工单-流程--工单创建
     */
    private Map<Long, String> getWorkOrderProcessList(Set<Long> workOrderIdSet) {
        Map<Long, String> map = new HashMap<>(16);
        if (CollectionUtils.isEmpty(workOrderIdSet)) {
            return map;
        }
        LambdaQueryWrapper<WorkorderProcess> query = new LambdaQueryWrapper<>();
        query.eq(WorkorderProcess::getProcessState, WorkOrderState.PENDING.getCode());
        query.in(WorkorderProcess::getWorkorderId, workOrderIdSet);
        query.orderByDesc(WorkorderProcess::getId);
        List<WorkorderProcess> workorderProcessList = workorderProcessService.list(query);
        if (CollectionUtils.isEmpty(workorderProcessList)) {
            return map;
        }
        workorderProcessList.forEach(workorderProcess -> map.put(workorderProcess.getWorkorderId(), workorderProcess.getContent()));
        return map;
    }


    /**
     * 获取工单分配内容
     */
    private WorkOrderContent getWorkOrderProcessContent(Map<Long, String> workOrderProcessMap, Long parentId, HealthExtraInfo healthExtraInfo, boolean hasTransmit) {
        WorkOrderContent workOrderContent = new WorkOrderContent();
        if (workOrderProcessMap.get(parentId) != null) {
            workOrderContent = JsonUtils.parseObject(workOrderProcessMap.get(parentId), WorkOrderContent.class);
        }
        workOrderContent.setOperateTime(new Date());
        workOrderContent.setOperateAccount("系统");
        if (hasTransmit) {
            workOrderContent.setOperateAction(OperateActionEnum.TRANSMIT_ALLOCATE.getCode());
        } else {
            workOrderContent.setOperateAction(OperateActionEnum.ALLOCATE.getCode());
        }
        workOrderContent.setProcessorName(healthExtraInfo.getAcceptorName());
        workOrderContent.setDetail("工单待处理");
        return workOrderContent;
    }

    private List<BusinessEventRecordReq> createBusinessEventRecordReqList(List<WorkorderInfo> workorderInfos) {
        List<BusinessEventRecordReq> businessEventRecordReqs = new ArrayList<>();
        List<Long> ids = workorderInfos.stream().map(WorkorderInfo::getId).collect(Collectors.toList());
        List<WorkorderInfo> infos = workorderInfoService.getByIds(ids);
        for (WorkorderInfo workorderInfo : infos) {
            BusinessEventRecordReq businessEventRecordReq = eventRecordService.initRequestParam(workorderInfo);
            if (Objects.equals(MIN_LOCAL_DATE_TIME, workorderInfo.getDealTime())) {
                businessEventRecordReq.setEventType(BuriedPointEventType.WORK_ORDER_UNPROCESSED_ALLOCATION.getCode());
            } else {
                businessEventRecordReq.setEventType(BuriedPointEventType.WORK_ORDER_ROLLBACK_ALLOCATION.getCode());
            }
            businessEventRecordReq.setEventTime(LocalDateTime.now());
            if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
                businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
            }
            businessEventRecordReqs.add(businessEventRecordReq);
        }
        return businessEventRecordReqs;
    }

}
