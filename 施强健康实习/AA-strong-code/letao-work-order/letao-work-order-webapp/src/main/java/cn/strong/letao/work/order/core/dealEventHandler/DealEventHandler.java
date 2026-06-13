package cn.strong.letao.work.order.core.dealEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.core.invalidEventHandler.FollowingPushCompletedEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.deal.DealEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.DealEventRespDto;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
public  class DealEventHandler implements WorkOrderEventHandler<DealEventReq, DealEventRespDto> {

    private static final List<Integer> FINAL_STATUS_LIST = Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.INVALID.getCode());

    private static final List<Integer> BD_DEAL_TO_DA_INVALID_BUSINESS_TYPES = Arrays.asList(WorkOrderBusinessType.RENEWAL_APPLICATION.getCode(),
            WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
    private static final List<Integer> DA_DEAL_TO_BD_INVALID_BUSINESS_TYPES = Arrays.asList(WorkOrderBusinessType.TO_BE_PAY.getCode(),
            WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    FollowingPushCompletedEventHandler followingPushCompletedEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    /**
     * 入参类型需要定义
     * @param request
     * @return
     */
    @Override
    public DealEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DealEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<DealEventReq, DealEventRespDto> event) {
        checkParams(event);
        handleDeal(event);
    }

    private void checkParams(WorkOrderEvent<DealEventReq, DealEventRespDto> event) {
        Asserts.notNull(event);
        Asserts.notNull(event.request());
        Long workOrderId=event.request().getWorkOrderId();
        Asserts.notNull(workOrderId,"工单id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(event.request().getRequestId()),"已经在处理了");
    }

    public void handleDeal(WorkOrderEvent<DealEventReq, DealEventRespDto> event) {
        DealEventReq request = event.request();
        WorkorderInfo workorderInfo = workorderInfoService.getById(request.getWorkOrderId());
        Asserts.notNull(workorderInfo, "未找到工单，workOrderId=" + request.getWorkOrderId());
        //增加处理状态
        LocalDateTime dealTime = LocalDateTime.now();
        addDealStatus(workorderInfo,event, dealTime);
        //待处理的工单才能处理
        if(!WorkOrderState.PENDING.getCode().equals(workorderInfo.getState())){
            return;
        }
        //更新工单状态
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setState(WorkOrderState.DOING.getCode());
        update.setDealTime(dealTime);
        // 设置首次处理时间
        setFirstTimeForDaWorkOrder(workorderInfo, update);
        // 设置工单关联
        addRelationWorkOrder(workorderInfo, update);
        workorderInfoService.updateById(update);

        //储存工单流程
        String processTitle=getProcessTitle(workorderInfo, request);
        WorkOrderContent workOrderContent=getWorkOrderContent(request.getContent(),workorderInfo);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, workOrderContent, WorkOrderEventType.DEAL_EVENT, WorkOrderState.DOING,processTitle);
        //特定工单处理
        specialDeal(workorderInfo);
        // 健管抢单，BD失效逻辑处理
        invalidBdWorkOrderIfDaDeal(workorderInfo);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_HANDLE, request.getReason());
    }

    private void invalidBdWorkOrderIfDaDeal(WorkorderInfo workorderInfo) {
        if (!WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            return;
        }
        Long parentId = workorderInfo.getParentId();
        if (Objects.isNull(parentId) || parentId <= 0) {
            return;
        }
        if (DA_DEAL_TO_BD_INVALID_BUSINESS_TYPES.contains(workorderInfo.getBusinessType())) {
            WorkorderInfo bdWorkOrder = workorderInfoService.getById(parentId);
            if (Objects.isNull(bdWorkOrder) || FINAL_STATUS_LIST.contains(bdWorkOrder.getState())) {
                return;
            }
            // BD失效处理
            globalCommonEventHandler.invalidWorkOrderBatch(Collections.singletonList(bdWorkOrder), SecondStateEnum.CONDITION_INVALID.getCode(), WorkOrderEventType.DEAL_EVENT);
            // 失效BD工单关联的待办
            globalCommonEventHandler.invalidRelatedTodoTask(bdWorkOrder);
            eventRecordService.saveEventRecord(bdWorkOrder, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, "健管抢单，BD工单失效");
        }
    }

    private static void setFirstTimeForDaWorkOrder(WorkorderInfo workorderInfo, WorkorderInfo updateWorkOrderInfo) {
        if (!WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            return;
        }
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        if (Objects.nonNull(healthExtraInfo.getFirstDealTime())) {
            return;
        }
        healthExtraInfo.setFirstDealTime(updateWorkOrderInfo.getDealTime());
        updateWorkOrderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
    }

    private void specialDeal(WorkorderInfo workorderInfo) {
        //待付款工单-关联工单处理
        dealRelationWorkOrder(workorderInfo);
        //续方工单处理
        dealRenewalWorkOrder(workorderInfo);
    }

    private void dealRenewalWorkOrder(WorkorderInfo workorderInfo) {
        //续方、复诊提醒-销售工单处理中 健管工单失效
        if (!WorkOrderType.BD_REPLY.getCode().equals(workorderInfo.getType())) {
            return;
        }
        if (!BD_DEAL_TO_DA_INVALID_BUSINESS_TYPES.contains(workorderInfo.getBusinessType())) {
            return;
        }
        List<WorkorderInfo> workorderInfoList=workorderInfoService.getWorkOrderByParentIdAndType(workorderInfo.getId(),globalCommonEventHandler.getNoCompleteState());
        followingPushCompletedEventHandler.assistantCommonInvalidDeal(workorderInfoList,WorkOrderEventType.DEAL_EVENT);
        eventRecordService.saveBatchEventRecord(eventRecordService.createAutoCompleteEventRecord(workorderInfoList, "工单：" + workorderInfo.getId() + "工单处理中,相关工单进行变更"));

    }

    private void dealRelationWorkOrder(WorkorderInfo workorderInfo) {
        //待支付(代办)-销售工单处理中 健管工单失效
        if(!(WorkOrderBusinessType.TO_BE_PAY.getCode().equals(workorderInfo.getBusinessType())
                && WorkOrderType.AGENT.getCode().equals(workorderInfo.getType()))){
            return;
        }
        List<WorkorderInfo> workorderInfoList=workorderInfoService.getWorkOrderByParentIdAndType(workorderInfo.getId(),globalCommonEventHandler.getNoCompleteState());
        followingPushCompletedEventHandler.assistantCommonInvalidDeal(workorderInfoList,WorkOrderEventType.DEAL_EVENT);
        eventRecordService.saveBatchEventRecord(eventRecordService.createAutoCompleteEventRecord(workorderInfoList, "工单：" + workorderInfo.getId() + "工单处理中,相关工单进行变更"));
    }

    /**
     * 待处理/处理中的工单处理成功
     * 失效/完成的工单 处理失败
     */
    private void addDealStatus(WorkorderInfo workorderInfo, WorkOrderEvent<DealEventReq, DealEventRespDto> event, LocalDateTime dealTime) {
        DealEventRespDto dealEventRespDto=new DealEventRespDto();
        dealEventRespDto.setDealTime(dealTime);
        dealEventRespDto.setDealStatus(DealStatusEnum.FAIL.getCode());
        if(WorkOrderState.PENDING.getCode().equals(workorderInfo.getState()) ||
                WorkOrderState.DOING.getCode().equals(workorderInfo.getState())){
            dealEventRespDto.setDealStatus(DealStatusEnum.SUCCESS.getCode());
        }
        event.response(dealEventRespDto);
    }


    private WorkOrderContent getWorkOrderContent(WorkOrderContent content,WorkorderInfo workorderInfo) {
        HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
        if(content==null){
            content=new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setOperateAccount(healthExtraInfo.getAcceptorName());
        content.setOperateErpSn(healthExtraInfo.getErpSn());
        content.setOperateAction(OperateActionEnum.DEAL.getCode());
        content.setProcessorName("-");
        content.setDetail("工单处理中");
        return content;
    }

    private String getProcessTitle(WorkorderInfo workorderInfo, DealEventReq request) {
        if (Objects.nonNull(request.getProcessTitle())) {
            return request.getProcessTitle();
        }
//        HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
        if(WorkOrderType.BD_REPLY.getCode().equals(workorderInfo.getType()) || WorkOrderType.AGENT.getCode().equals(workorderInfo.getType())) {
//            return String.format(ProcessTitleConstant.BD_COMMON_DEAL,healthExtraInfo.getUcBDName());
            return ProcessTitleConstant.BD_DEAL;
        }
        if(WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())){
            return ProcessTitleConstant.ASSISTANT_DEAL;
        }
        return "";
    }

    /**
     * 关联逻辑，同一个医患关系，存在处理过，但未达到最终状态的工单
     * 在工单首次处理时，进行关联
     * @param workorderInfo
     * @param updateWorkorderInfo
     */
    private void addRelationWorkOrder(WorkorderInfo workorderInfo, WorkorderInfo updateWorkorderInfo) {
        if (!WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            return;
        }
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        if (Objects.isNull(healthExtraInfo.getUcDoctorId()) && Objects.isNull(healthExtraInfo.getUcPatientId())) {
            return;
        }
        List<WorkorderInfo> workorderInfos = workorderInfoService.queryRelationList(workorderInfo);
        Long relationSign = workorderInfos.stream()
                .map(WorkorderInfo::getRelationSign)
                .filter(Objects::nonNull)
                .filter(sign -> !sign.equals(0L))
                .findFirst().orElse(IdUtil.getId());
        updateWorkorderInfo.setRelationSign(relationSign);
    }

}
