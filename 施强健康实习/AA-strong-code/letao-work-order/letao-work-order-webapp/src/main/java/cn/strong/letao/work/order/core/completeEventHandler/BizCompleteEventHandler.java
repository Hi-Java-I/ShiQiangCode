package cn.strong.letao.work.order.core.completeEventHandler;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.BizCompleteEventReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author wangjie
 */
@Api("业务完成事件处理器")
@Component
@Slf4j
public class BizCompleteEventHandler extends BaseCompleteEventHandler<BizCompleteEventReq, Object> {
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public BizCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BizCompleteEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<BizCompleteEventReq, Object> event) {
        checkParam(event);
        BizCompleteEventReq request = event.request();
        //更新工单信息
        List<WorkorderInfo> workOrderInfoList = updateWorkOrderInfo(request);
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }
        //保存工单流程
        saveWorkOrderProcess(workOrderInfoList, request);
        //完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workOrderInfoList, MsgStatusEnum.FINISHED.getCode());
        //工单完成查询相关工单进行失效处理
        dealRelationWorkOrder(workOrderInfoList);
        eventRecordService.saveBatchEventRecord(workOrderInfoList, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, request.getReason());
        event.response(WorkOrderResp.builder().workOrderIds(CollectionUtils.convertToSet(workOrderInfoList, WorkorderInfo::getId)).build());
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

    private void saveWorkOrderProcess(List<WorkorderInfo> workorderInfos, BizCompleteEventReq request) {
        workorderInfos.forEach(workorderInfo -> {
            String processTitle = getProcessTitle(workorderInfo, request.getProcessTitle());
            WorkOrderContent workOrderContent = getWorkOrderContent(request.getContent(), workorderInfo);
            globalCommonEventHandler.setContentIfAutoCompleteForDaFollow(workOrderContent, workorderInfo, workorderInfo.getState());
            globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, workOrderContent, WorkOrderEventType.COMPLETE_EVENT, WorkOrderState.FINISHED, processTitle);
        });
    }

    private List<WorkorderInfo> updateWorkOrderInfo(BizCompleteEventReq request) {
        WorkOrderInfoQueryReq workOrderInfoQueryReq = BeanUtil.copyProperties(request, WorkOrderInfoQueryReq.class);
        workOrderInfoQueryReq.setStateList(new ArrayList<>(globalCommonEventHandler.getNoCompleteState()));
        List<WorkOrderInfoRespDto> workOrderInfoRespDtoList = workorderInfoService.queryWorkOrderList(workOrderInfoQueryReq);
        if (CollectionUtils.isEmpty(workOrderInfoRespDtoList)) {
            log.warn("未找到工单, request={}", request);
            return Collections.emptyList();
        }

        List<WorkorderInfo> workOrderInfoList = BeanUtil.copyToList(workOrderInfoRespDtoList, WorkorderInfo.class);

        List<WorkorderInfo> updateWorkorderInfoList = Lists.newArrayList();
        LocalDateTime nowTime = LocalDateTime.now();
        for (WorkorderInfo workorderInfo : workOrderInfoList) {
            WorkorderInfo update = new WorkorderInfo();
            update.setId(workorderInfo.getId());
            if (!WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
                update.setState(WorkOrderState.FINISHED.getCode());
                update.setCompleteTime(nowTime);
                update.setDuration(Duration.between(workorderInfo.getStartTime(), nowTime).getSeconds());
            }
            HealthExtraInfo extraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            extraInfo.setCompleteType(request.getCompleteType());
            update.setExtraInfo(JsonUtils.toJSONString(extraInfo));
            if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType()) && !WorkOrderState.DOING.getCode().equals(workorderInfo.getState())) {
                update.setState(WorkOrderState.FINISHED.getCode());
            }
            globalCommonEventHandler.setStateTagIfAutoCompleteForDa(update, workorderInfo);
            updateWorkorderInfoList.add(update);
        }

        workorderInfoService.updateBatchById(updateWorkorderInfoList);
        return workOrderInfoList;
    }

    public void checkParam(WorkOrderEvent<BizCompleteEventReq, Object> event) {
        Asserts.notNull(event);
        BizCompleteEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getRequestId(), "事件请求id不能为空");
        Asserts.notNull(request.getBusinessType(), "工单业务类型不能为空");
        if (ObjectUtils.allNull(request.getUcDoctorId(), request.getUcPatientId())) {
            throw new ParamValiateException("患者id和医生id不能同时为空");
        }
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

}
