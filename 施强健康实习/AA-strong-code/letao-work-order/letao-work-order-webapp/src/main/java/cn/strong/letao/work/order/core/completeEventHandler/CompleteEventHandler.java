package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.CompleteEventReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author wangjie
 */
@Slf4j
@Api("工单完成事件处理器")
@Component
public class CompleteEventHandler extends BaseCompleteEventHandler<CompleteEventReq, Object> {
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;
    /**
     * 工单的最终状态。 完成/失效
     */
    private static final List<Integer> FINAL_STATUS_LIST = Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.INVALID.getCode());

    @Override
    public CompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, CompleteEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<CompleteEventReq, Object> event) {
        WorkorderInfo workorderInfo=checkParam(event);
        CompleteEventReq request = event.request();

        //更新工单信息
        updateWorkOrderInfo(request, workorderInfo);
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, request);
        //完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workorderInfo, MsgStatusEnum.FINISHED.getCode());
        //工单完成查询相关工单进行失效处理
        dealRelationWorkOrder(workorderInfo);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_COMPLETE_EVENT, request.getReason());
    }

    private void dealRelationWorkOrder(WorkorderInfo workorderInfo) {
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
    }

    private void saveWorkOrderProcess(WorkorderInfo workorderInfo, CompleteEventReq request) {
        String processTitle = getProcessTitle(workorderInfo, request.getProcessTitle());
        WorkOrderContent workOrderContent = getWorkOrderContent(request.getContent(), workorderInfo);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, workOrderContent, WorkOrderEventType.COMPLETE_EVENT, WorkOrderState.FINISHED, processTitle);
    }

    private void updateWorkOrderInfo(CompleteEventReq request, WorkorderInfo workorderInfo) {
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setState(WorkOrderState.FINISHED.getCode());
        if (request.getCompleteState() != null) {
            update.setSubState(globalCommonEventHandler.getSubStateJson(request.getCompleteState()));
        }
        update.setCompleteTime(LocalDateTime.now());
        update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());
        HealthExtraInfo extraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        extraInfo.setCompleteType(request.getCompleteType());
        extraInfo.setCompleteWay(request.getCompleteWay());

        if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            // 工单完成时清除分配标签
            extraInfo.setAllocateTag(null);
        }
        update.setExtraInfo(JsonUtils.toJSONString(extraInfo));
        if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            if (Objects.nonNull(request.getCompleteWay()) && request.getCompleteWay() == 1) {
                update.setStateTag(StateTagEnum.DA_COMPLETE.getCode());
                workorderInfo.setStateTag(StateTagEnum.DA_COMPLETE.getCode());
            }
            update.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());
        }
        workorderInfoService.updateById(update);
    }

    public WorkorderInfo checkParam(WorkOrderEvent<CompleteEventReq, Object> event) {
        Asserts.notNull(event);
        CompleteEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getWorkOrderId());
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");

        WorkorderInfo workorderInfo = workorderInfoService.getById(request.getWorkOrderId());
        Asserts.notNull(workorderInfo, "未找到工单，workOrderId=" + request.getWorkOrderId());
        Assert.isTrue(!FINAL_STATUS_LIST.contains(workorderInfo.getState()),"该工单已结束");
        return workorderInfo;
    }

    @Override
    WorkOrderContent getWorkOrderContent(WorkOrderContent content, WorkorderInfo workorderInfo) {
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        if (content == null) {
            content = new WorkOrderContent();
        }
        if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            content.setOperateTime(new Date());
            if (StateTagEnum.AUTO_COMPLETE.getCode().equals(workorderInfo.getStateTag())) {
                content.setOperateAccount(healthExtraInfo.getAcceptorName());
                content.setOperateErpSn(healthExtraInfo.getErpSn());
                content.setOperateAction(OperateActionEnum.AUTO_COMPLETE.getCode());
                content.setProcessorName("-");
                content.setDetail("工单自动完成健管点击完成");
            } else {
                content.setOperateAccount(healthExtraInfo.getAcceptorName());
                content.setOperateErpSn(healthExtraInfo.getErpSn());
                content.setOperateAction(OperateActionEnum.ASSISTANT_COMPLETE.getCode());
                content.setProcessorName("-");
                content.setDetail("健管点击完成");
            }
        } else {
            content.setOperateTime(new Date());
            content.setOperateAccount(healthExtraInfo.getAcceptorName());
            content.setOperateErpSn(healthExtraInfo.getErpSn());
            content.setOperateAction(OperateActionEnum.COMPLETE.getCode());
            content.setProcessorName("-");
            content.setDetail("工单已完成");
        }
        return content;
    }

}
