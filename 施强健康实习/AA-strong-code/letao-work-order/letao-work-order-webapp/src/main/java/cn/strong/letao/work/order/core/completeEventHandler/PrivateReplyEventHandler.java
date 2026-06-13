package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.PrivateReplyType;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.complete.PrivateReplyEventReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author wangjie
 */
@Api("私聊回复事件")
@Component
@Slf4j
public class PrivateReplyEventHandler extends BaseCompleteEventHandler<PrivateReplyEventReq,Object> {
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public PrivateReplyEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, PrivateReplyEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<PrivateReplyEventReq, Object> event) {
        checkParam(event);
        PrivateReplyEventReq request = event.request();
        //根据私聊群id查询工单列表
        List<WorkorderInfo> workorderInfoList = workorderInfoService.getByAssistantPatientGroupId(
                request.getAssistantPatientGroupId(), globalCommonEventHandler.getNoCompleteState(), WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
        if (CollectionUtils.isEmpty(workorderInfoList)) {
            return;
        }
        Map<Integer, List<WorkorderInfo>> workOrderListMap = workorderInfoList.stream().collect(Collectors.groupingBy(WorkorderInfo::getType));
        //医助回复
        if (PrivateReplyType.ASSISTANT.getCode().equals(request.getType())) {
            assistantReply(workOrderListMap, event);
        } else if (PrivateReplyType.BD.getCode().equals(request.getType())) {
            bdReply(workOrderListMap, request, event);
        } else if (PrivateReplyType.PATIENT_ALL_MSG_REVOKE.getCode().equals(request.getType())) {
            patientAllMsgRevoke(workOrderListMap, event);
        }
    }

    private void bdReply(Map<Integer, List<WorkorderInfo>> workOrderListMap, PrivateReplyEventReq request, WorkOrderEvent<PrivateReplyEventReq, Object> event) {
        List<WorkorderInfo> bdList=workOrderListMap.get(WorkOrderType.BD_REPLY.getCode());
        if(CollectionUtils.isNotEmpty(bdList)){
            bdReplyComplete(bdList,request);

            event.response(WorkOrderResp.builder().workOrderIds(CollectionUtils.convertToSet(bdList, WorkorderInfo::getId)).build());
        }
    }

    private void bdReplyComplete(List<WorkorderInfo> bdList, PrivateReplyEventReq request) {
        //目前私聊只会有一个工单
        WorkorderInfo workorderInfo=bdList.get(0);
        workorderInfo.setState(WorkOrderState.FINISHED.getCode());
        //bd工单完成
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setState(workorderInfo.getState());
        update.setCompleteTime(LocalDateTime.now());
        update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());
        workorderInfoService.updateById(update);

        HealthExtraInfo extraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);

//        String processTitle=String.format(ProcessTitleConstant.PRIVATE_BD_COMPLETE,extraInfo.getUcBDName());
        String processTitle = ProcessTitleConstant.BD_PRIVATE_COMPLETE;
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, request.getContent(), WorkOrderEventType.PRIVATE_REPLY_EVENT, WorkOrderState.FINISHED,processTitle);
        //完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workorderInfo, MsgStatusEnum.FINISHED.getCode());
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_COMPLETE_EVENT, request.getReason());
    }

    private void assistantReply(Map<Integer, List<WorkorderInfo>> workOrderListMap, WorkOrderEvent<PrivateReplyEventReq, Object> event) {
        List<WorkorderInfo> bdList=workOrderListMap.get(WorkOrderType.BD_REPLY.getCode());
        if(CollectionUtils.isNotEmpty(bdList)){
            //bd工单失效
            globalCommonEventHandler.invalidWorkOrderBatch(bdList, SecondStateEnum.CONDITION_INVALID.getCode(),WorkOrderEventType.PRIVATE_REPLY_EVENT);
            eventRecordService.saveBatchEventRecord(bdList, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, "医助回复");
            event.response(WorkOrderResp.builder().workOrderIds(CollectionUtils.convertToSet(bdList, WorkorderInfo::getId)).build());
        }

    }

    private void patientAllMsgRevoke(Map<Integer, List<WorkorderInfo>> workOrderListMap, WorkOrderEvent<PrivateReplyEventReq, Object> event) {
        List<WorkorderInfo> bdList = workOrderListMap.get(WorkOrderType.BD_REPLY.getCode());
        if (CollectionUtils.isNotEmpty(bdList)) {
            //bd工单失效
            globalCommonEventHandler.invalidWorkOrderBatch(bdList, SecondStateEnum.CONDITION_INVALID.getCode(), WorkOrderEventType.PRIVATE_REPLY_EVENT);
            eventRecordService.saveBatchEventRecord(bdList, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, "患者所有消息撤回");
            event.response(WorkOrderResp.builder().workOrderIds(CollectionUtils.convertToSet(bdList, WorkorderInfo::getId)).build());
        }
        List<WorkorderInfo> assistantList = workOrderListMap.get(WorkOrderType.DA_FOLLOW.getCode());
        if (CollectionUtils.isNotEmpty(assistantList)) {
            // 健管工单变为自动完成
            List<WorkorderInfo> updateWorkOrderInfoList = Lists.newArrayList();
            for (WorkorderInfo workorderInfo : assistantList) {
                WorkorderInfo updateWorkOrderInfo = new WorkorderInfo();
                updateWorkOrderInfo.setId(workorderInfo.getId());
                updateWorkOrderInfo.setStateTag(StateTagEnum.AUTO_COMPLETE.getCode());
                updateWorkOrderInfoList.add(updateWorkOrderInfo);
            }
            eventRecordService.saveBatchEventRecord(updateWorkOrderInfoList, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, "患者所有消息撤回");
            workorderInfoService.updateBatchById(updateWorkOrderInfoList);
        }
    }

    private void checkParam(WorkOrderEvent<PrivateReplyEventReq, Object> event) {
        Asserts.notNull(event);
        Asserts.notNull(event.request());
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(event.request().getRequestId()),"已经在处理了");
        Asserts.notNull(event.request().getType(),"回复人类型不能为空");
        Asserts.notBlank(event.request().getAssistantPatientGroupId(),"私聊群组id不能为空");
        Asserts.notNull(event.request().getContent(),"私聊内容不能为空");
        log.info("私聊回复参数:"+JsonUtils.toJSONString(event));
    }

}
