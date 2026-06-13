package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.core.invalidEventHandler.FollowingPushCompletedEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.RenewalApplicationCompleteEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * @author wangjie
 * 2023/3/21 16:51
 */
@Api("续方完成")
@Component
@Slf4j
public class RenewalApplicationCompleteEventHandler implements WorkOrderEventHandler<RenewalApplicationCompleteEventReq,Object> {

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    FollowingPushCompletedEventHandler followingPushCompletedEventHandler;
    @Resource
    EventRecordService eventRecordService;

    @Override
    public RenewalApplicationCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,RenewalApplicationCompleteEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<RenewalApplicationCompleteEventReq, Object> event) {
        checkParam(event);
        RenewalApplicationCompleteEventReq request = event.request();
        //更新工单信息
        WorkorderInfo workorderInfo =updateWorkOrderInfo(request);
        //保存工单流程
        saveWorkOrderProcess(workorderInfo);
        //完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workorderInfo, MsgStatusEnum.FINISHED.getCode());
        //工单完成查询相关工单进行失效处理
        dealRelationWorkOrder(workorderInfo);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, request.getReason());
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
    }

    private void checkParam(WorkOrderEvent<RenewalApplicationCompleteEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        RenewalApplicationCompleteEventReq request = event.request();
        Asserts.notNull(request,"参数不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"续方申请完成已经在处理了");
    }

    private WorkorderInfo updateWorkOrderInfo(RenewalApplicationCompleteEventReq request) {
        WorkorderInfo workorderInfo = null;
        if(request.getWorkOrderId()!=null){
            workorderInfo=workorderInfoService.getById(request.getWorkOrderId());
        }
        if(workorderInfo==null && request.getMedicationRequireId()!=null){
            workorderInfo=getBdByMedicationRequireId(request.getMedicationRequireId());
        }
        Asserts.notNull(workorderInfo, "未找到续方工单=" + JsonUtils.toJSONString(request));

        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setState(WorkOrderState.FINISHED.getCode());
        update.setCompleteTime(LocalDateTime.now());
        update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());

        HealthExtraInfo extraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
        extraInfo.setCompleteType(request.getCompleteType());
        update.setExtraInfo(JsonUtils.toJSONString(extraInfo));
        globalCommonEventHandler.setStateTagIfAutoCompleteForDa(update, workorderInfo);
        workorderInfoService.updateById(update);
        return workorderInfo;
    }

    private WorkorderInfo getBdByMedicationRequireId(Long medicationRequireId) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("extra_info->'$.medicationRequireId'",medicationRequireId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
        queryWrapper.eq("type",WorkOrderType.BD_REPLY.getCode());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("tenant_id",TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void saveWorkOrderProcess(WorkorderInfo workorderInfo) {
        //工单处理过程
        String processTitle = ProcessTitleConstant.BD_OTHER_COMPLETE;
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, new WorkOrderContent(), WorkOrderEventType.RENEWAL_APPLICATION_COMPLETE_EVENT, WorkOrderState.FINISHED, processTitle);
    }
    private void dealRelationWorkOrder(WorkorderInfo workorderInfo) {
        List<WorkorderInfo> relationWorkOrderInfo = workorderInfoService.getWorkOrderByParentIdAndType(workorderInfo.getId(), globalCommonEventHandler.getNoCompleteState());
        followingPushCompletedEventHandler.assistantCommonInvalidDeal(relationWorkOrderInfo,WorkOrderEventType.RENEWAL_APPLICATION_COMPLETE_EVENT);
        eventRecordService.saveBatchEventRecord(eventRecordService.createAutoCompleteEventRecord(relationWorkOrderInfo, "工单：" + workorderInfo.getId() + "完成,相关工单进行变更"));
    }
}
