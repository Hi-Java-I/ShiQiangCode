package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Slf4j
public abstract class InvalidCommonEventHandler<REQ, RESP> implements WorkOrderEventHandler<REQ, RESP> {
    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    WorkorderProcessService workorderProcessService;

    @Resource
    TransactionTemplate transactionTemplate;
    @Resource
    EventRecordService eventRecordService;

    /**
     * 健管工单失效处理
     */
    public void  assistantCommonInvalidDeal(List<WorkorderInfo> workOrderInfoList,WorkOrderEventType workOrderEventType){
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        //失效工单列表
        List<WorkorderInfo> invalidList=workOrderInfoList.stream().filter(info->!WorkOrderState.DOING.getCode().equals(info.getState())).collect(Collectors.toList());
        globalCommonEventHandler.invalidWorkOrderBatch(invalidList, SecondStateEnum.CONDITION_INVALID.getCode(), workOrderEventType);
        //处理中失效
        List<WorkorderInfo> doingInvalidList=workOrderInfoList.stream().filter(info->WorkOrderState.DOING.getCode().equals(info.getState())).collect(Collectors.toList());
        globalCommonEventHandler.dealDoingInvalidBatch(doingInvalidList,workOrderEventType);
    }

    /**
     * 更新工单信息
     */
    public void updateWorkOrderInfo(WorkorderInfo info, Integer secondState) {
        info.setState(WorkOrderState.INVALID.getCode());
        info.setSubState(globalCommonEventHandler.getSubStateJson(secondState));
        info.setCompleteUserId(0L);
        info.setCompleteTime(LocalDateTime.now());
        info.setDuration(Duration.between(info.getStartTime(), LocalDateTime.now()).getSeconds());

        WorkorderInfo toUpdate = new WorkorderInfo();
        toUpdate.setId(info.getId());
        toUpdate.setState(info.getState());
        toUpdate.setSubState(info.getSubState());
        toUpdate.setCompleteUserId(info.getCompleteUserId());
        toUpdate.setCompleteTime(info.getCompleteTime());
        toUpdate.setDuration(info.getDuration());
        globalCommonEventHandler.setStateTagIfAutoCompleteForDa(toUpdate, info);
        workorderInfoService.updateById(toUpdate);
    }

    void updateWorkOrderInfoBatch(List<WorkorderInfo> workOrderInfoList,Integer secondState){
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        //批量更新
        List<WorkorderInfo> updateList=new ArrayList<>();
        for(WorkorderInfo workorderInfo:workOrderInfoList){
            workorderInfo.setState(WorkOrderState.INVALID.getCode());
            workorderInfo.setSubState(globalCommonEventHandler.getSubStateJson(secondState));
            workorderInfo.setCompleteUserId(0L);
            workorderInfo.setCompleteTime(LocalDateTime.now());
            workorderInfo.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());

            WorkorderInfo toUpdate = new WorkorderInfo();
            toUpdate.setId(workorderInfo.getId());
            toUpdate.setState(workorderInfo.getState());
            toUpdate.setSubState(workorderInfo.getSubState());
            toUpdate.setCompleteUserId(workorderInfo.getCompleteUserId());
            toUpdate.setCompleteTime(workorderInfo.getCompleteTime());
            toUpdate.setDuration(workorderInfo.getDuration());
            globalCommonEventHandler.setStateTagIfAutoCompleteForDa(toUpdate, workorderInfo);
            updateList.add(toUpdate);
        }
        workorderInfoService.updateBatchById(updateList);
    }


    void saveInvalidWorkOrderProcess(WorkorderInfo workorderInfo,Integer workOrderEventType, Integer beforeState) {
        WorkOrderContent workOrderContent=globalCommonEventHandler.getInvalidWorkOrderContent(SecondStateEnum.CONDITION_INVALID.getCode());
        globalCommonEventHandler.setContentIfAutoCompleteForDaFollow(workOrderContent, workorderInfo, beforeState);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo,workOrderContent,workOrderEventType, ProcessTitleConstant.ASSISTANT_COMMON_CONDITION_INVALID);
    }

    public List<BusinessEventRecordReq> createBusinessEventRecordReqList(List<WorkorderInfo> workorderInfos, String eventReason) {
        List<BusinessEventRecordReq> businessEventRecordReqs = new ArrayList<>();
        List<Long> ids = workorderInfos.stream().map(WorkorderInfo::getId).collect(Collectors.toList());
        List<WorkorderInfo> infos = workorderInfoService.getByIds(ids);
        for (WorkorderInfo workorderInfo : infos) {
            BusinessEventRecordReq businessEventRecordReq = eventRecordService.initRequestParam(workorderInfo);
            BuriedPointEventType type = BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT;
            // 健管工单是自动完成，BD工单直接失效
            if (!WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())){
                type = BuriedPointEventType.WORK_ORDER_INVALID_EVENT;
            }
            businessEventRecordReq.setEventType(type.getCode());
            businessEventRecordReq.setEventReason(eventReason);
            businessEventRecordReq.setEventTime(LocalDateTime.now());
            if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
                businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
            }
            businessEventRecordReqs.add(businessEventRecordReq);
        }
        return businessEventRecordReqs;
    }

    /**
     * bd工单失效--公共处理方法
     * @param workorderInfo 工单
     */
    protected void bdCommonInvalidDeal(WorkorderInfo workorderInfo) {
        if(workorderInfo==null){
            return;
        }
        updateWorkOrderInfoForBd(workorderInfo, SecondStateEnum.CONDITION_INVALID.getCode());
        saveInvalidProcessForBd(workorderInfo, WorkOrderEventType.AGREEMENT_DELETE_EVENT.getCode());
    }

    /**
     * 工单批量失效
     * @param workOrderInfoList 工单列表
     * @param processTitle 工单失效标题
     * @param workOrderEventType 事件类型
     */
    protected void invalidBatchCommonDeal(List<WorkorderInfo> workOrderInfoList, String processTitle,Integer workOrderEventType) {
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        //批量更新工单
        updateWorkOrderInfoBatch(workOrderInfoList,SecondStateEnum.CONDITION_INVALID.getCode());
        //批量更行工单流程
        saveWorkOrderProcessBatch(workOrderInfoList, processTitle,workOrderEventType);
        //批量发送消息
        globalCommonEventHandler.sendMessageUpdateStatusBatch(workOrderInfoList, MsgStatusEnum.FINISHED.getCode());
        globalCommonEventHandler.bdWorkOrderInvalidNotice(workOrderInfoList);
    }

    private void saveWorkOrderProcessBatch(List<WorkorderInfo> workOrderInfoList, String processTitle,Integer workOrderEventType) {
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }
        List<WorkorderProcess> workorderProcessList = new ArrayList<>();
        for (WorkorderInfo workorderInfo : workOrderInfoList) {
            WorkOrderContent workOrderContent = null;
            if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
                workOrderContent = globalCommonEventHandler.getAutoCompleteWorkOrderContent(workorderInfo);
            }
            WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, workOrderContent, workOrderEventType,
                    workorderInfo.getState(), setSubStateJson(SecondStateEnum.CONDITION_INVALID.getCode()));
            workorderProcess.setProcessTitle(processTitle);
            workorderProcessList.add(workorderProcess);
        }
        workorderProcessService.saveBatch(workorderProcessList);
    }

    public String setSubStateJson(Integer secondState) {
        SubStateBo subStateBo=new SubStateBo();
        subStateBo.setSecondState(secondState);
        return JsonUtils.toJSONString(subStateBo);
    }

    private void saveInvalidProcessForBd(WorkorderInfo workorderInfo, Integer workOrderEventType) {
        WorkOrderContent workOrderContent=globalCommonEventHandler.getInvalidWorkOrderContent(SecondStateEnum.CONDITION_INVALID.getCode());
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo,workOrderContent,workOrderEventType, ProcessTitleConstant.ASSISTANT_COMMON_CONDITION_INVALID);
    }

    /**
     * 更新工单信息
     */
    private void updateWorkOrderInfoForBd(WorkorderInfo info, Integer secondState) {
        info.setState(WorkOrderState.INVALID.getCode());
        info.setSubState(globalCommonEventHandler.getSubStateJson(secondState));
        info.setCompleteUserId(0L);
        info.setCompleteTime(LocalDateTime.now());
        info.setDuration(Duration.between(info.getStartTime(), LocalDateTime.now()).getSeconds());

        WorkorderInfo toUpdate = new WorkorderInfo();
        toUpdate.setId(info.getId());
        toUpdate.setState(info.getState());
        toUpdate.setSubState(info.getSubState());
        toUpdate.setCompleteUserId(info.getCompleteUserId());
        toUpdate.setCompleteTime(info.getCompleteTime());
        toUpdate.setDuration(info.getDuration());
        workorderInfoService.updateById(toUpdate);
    }

}
