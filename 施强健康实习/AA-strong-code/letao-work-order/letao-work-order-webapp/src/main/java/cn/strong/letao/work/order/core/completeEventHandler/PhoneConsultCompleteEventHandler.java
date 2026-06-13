package cn.strong.letao.work.order.core.completeEventHandler;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.PhoneConsultCompleteEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 电话咨询完成事件处理器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 09:42 2025/11/19
 * @description ：电话咨询完成事件处理器
 */
@Component
@Slf4j
public class PhoneConsultCompleteEventHandler extends BaseCompleteEventHandler<PhoneConsultCompleteEventReq, Object> {
    @Override
    public PhoneConsultCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,PhoneConsultCompleteEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<PhoneConsultCompleteEventReq, Object> event) {
        this.checkParam(event);
        PhoneConsultCompleteEventReq request = event.request();
        List<WorkorderInfo> workOrderList = workorderInfoService.getWorkOrderListByUserId(request.getUcDoctorId(),request.getUcPatientId(), Sets.newHashSet(WorkOrderState.DOING.getCode(),
                        WorkOrderState.PENDING.getCode(),WorkOrderState.TO_BE_ALLOCATE.getCode()),
                WorkOrderBusinessType.PHONE_CONSULT.getCode(), null);
        if (CollUtil.isEmpty(workOrderList)) {
            log.info("未查询到任何正在处理中的电话问诊工单");
            return;
        }
        workOrderList = workOrderList.stream().filter(workorderInfo -> {
            HealthExtraInfo healthExtraInfo = JSON.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            return healthExtraInfo.getConsultId().equals(request.getCureConsultId());
        }).collect(Collectors.toList());
        if (CollUtil.isEmpty(workOrderList)) {
            log.info("未查询到任何该问诊单正在处理中的电话问诊工单");
            return;
        }
        log.info("正在处理中的电话问诊工单={}", JSON.toJSONString(workOrderList));
        List<WorkorderInfo> updateWorkorderInfoList = Lists.newArrayList();
        LocalDateTime nowTime = LocalDateTime.now();
        for (WorkorderInfo workorderInfo : workOrderList) {
            if (!WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
                workorderInfo.setState(WorkOrderState.FINISHED.getCode());
                workorderInfo.setCompleteTime(nowTime);
                workorderInfo.setDuration(Duration.between(workorderInfo.getStartTime(), nowTime).getSeconds());
                HealthExtraInfo healthExtraInfo = JSON.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
                healthExtraInfo.setCompleteType(request.getCompleteType());
                workorderInfo.setExtraInfo(JSON.toJSONString(healthExtraInfo));
            }
            if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType()) && !WorkOrderState.DOING.getCode().equals(workorderInfo.getState())) {
                workorderInfo.setState(WorkOrderState.FINISHED.getCode());
                HealthExtraInfo healthExtraInfo = JSON.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
                healthExtraInfo.setCompleteType(request.getCompleteType());
                workorderInfo.setExtraInfo(JSON.toJSONString(healthExtraInfo));
            }
            globalCommonEventHandler.setStateTagIfAutoCompleteForDa(workorderInfo, workorderInfo);
            updateWorkorderInfoList.add(workorderInfo);
        }
        workorderInfoService.updateBatchById(updateWorkorderInfoList);
        saveWorkOrderProcess(updateWorkorderInfoList, request);
        //工单完成查询相关工单进行失效处理
        dealRelationWorkOrder(updateWorkorderInfoList);
        eventRecordService.saveBatchEventRecord(updateWorkorderInfoList, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, request.getReason());
        event.response(WorkOrderResp.builder().workOrderIds(CollectionUtils.convertToSet(updateWorkorderInfoList, WorkorderInfo::getId)).build());

    }

    private void saveWorkOrderProcess(List<WorkorderInfo> workorderInfos, PhoneConsultCompleteEventReq request) {
        workorderInfos.forEach(workorderInfo -> {
            String processTitle = getProcessTitle(workorderInfo, request.getProcessTitle());
            WorkOrderContent workOrderContent = getWorkOrderContent(null, workorderInfo);
            globalCommonEventHandler.setContentIfAutoCompleteForDaFollow(workOrderContent, workorderInfo, workorderInfo.getState());
            globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, workOrderContent, WorkOrderEventType.COMPLETE_EVENT, WorkOrderState.FINISHED, processTitle);
        });
    }

    private void dealRelationWorkOrder(List<WorkorderInfo> workorderInfos) {
        workorderInfos.forEach(workorderInfo -> {
            List<WorkorderInfo> relationWorkOrderInfo = new ArrayList<>();
            Set<Integer> stateSet = globalCommonEventHandler.getNoCompleteState();
            if (WorkOrderType.BD_REPLY.getCode().equals(workorderInfo.getType())) {
                //查询工单Id是不是其他工单parentId
                relationWorkOrderInfo = workorderInfoService.getWorkOrderByParentIdAndType(workorderInfo.getId(), stateSet);
            }
            //将查询到的工单待处理，待分配的工单进行失效处理
            if (CollectionUtils.isNotEmpty(relationWorkOrderInfo)) {
                //失效处理
                globalCommonEventHandler.invalidWorkOrderBatch(relationWorkOrderInfo, SecondStateEnum.CONDITION_INVALID.getCode(), WorkOrderEventType.COMPLETE_EVENT);
                eventRecordService.saveBatchEventRecord(eventRecordService.createAutoCompleteEventRecord(relationWorkOrderInfo, "工单：" + workorderInfo.getId() + "完成,相关工单进行变更"));
            }
        });
    }

    private void checkParam(WorkOrderEvent<PhoneConsultCompleteEventReq, Object> event) {
        Asserts.notNull(event, "电话问诊完成事件不能为空");
        Asserts.notNull(event.request(), "电话问诊完成参数不能为空");
        PhoneConsultCompleteEventReq request = event.request();
        Asserts.notNull(request.getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getCureConsultId(), "问诊id不能为空");
    }
}
