package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.FollowingPushEventReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 疗效跟踪(待推送)
 * @author wangjie
 * 2023/2/7 20:39
 */
@Api("疗效跟踪(待推送)")
@Component
@Slf4j
public class FollowingPushCreateEventHandler extends CreateEventHandler<FollowingPushEventReq,Object>{

    @Override
    public FollowingPushEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,FollowingPushEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<FollowingPushEventReq, Object> event) {
        checkParam(event);
        FollowingPushEventReq request=event.request();
        //生成工单
        WorkorderInfo workOrderInfo=createHealthWorkOrder(WorkOrderBusinessType.FOLLOWING_PUSH.getCode(),request.getSource(),request.getTitle(),
                request.getPriority(),request.getRemark(),request.getExtraInfo(),request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(event.request().getContent()),
                WorkOrderEventType.FOLLOWING_PUSH_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        //处理失效工单,同一随访计划id 疗效跟踪(待推送)失效
        dealInvalidWorkOrder(workOrderInfo.getId(),request);
        // 触发埋点事件
        savePointEvent(workOrderInfo, request.getReason());
        event.response(workOrderInfo.getId());
    }

    private void dealInvalidWorkOrder(Long workOrderId,FollowingPushEventReq request) {
        //查询相同随访计划，待分配，待处理的疗效工单失效，处理中工单-增加失效标记
        List<WorkorderInfo> workOrderInfoList= workorderInfoService.getWorkOrderByFollUpPlanId(request.getExtraInfo().getFollUpPlanId(),
                globalCommonEventHandler.getNoCompleteState(),WorkOrderBusinessType.FOLLOWING_PUSH.getCode());
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        //过滤工单自己
        List<WorkorderInfo> invalidWorkOrderInfoList=workOrderInfoList.stream().filter(info-> !info.getId().equals(workOrderId)).collect(Collectors.toList());
        //失效工单列表
        List<WorkorderInfo> invalidList=invalidWorkOrderInfoList.stream().filter(info->!WorkOrderState.DOING.getCode().equals(info.getState())).collect(Collectors.toList());
        globalCommonEventHandler.invalidWorkOrderBatch(invalidList, SecondStateEnum.CONDITION_INVALID.getCode(),WorkOrderEventType.FOLLOWING_PUSH_CREATE_EVENT);
        //处理中失效
        List<WorkorderInfo> doingInvalidList=invalidWorkOrderInfoList.stream().filter(info->WorkOrderState.DOING.getCode().equals(info.getState())).collect(Collectors.toList());
        globalCommonEventHandler.dealDoingInvalidBatch(doingInvalidList);
    }

    private void checkParam(WorkOrderEvent<FollowingPushEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        FollowingPushEventReq request = event.request();
        Asserts.notNull(event.request(),"参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientName(), "患者姓名不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorName(), "医生姓名不能为空");
        Asserts.notNull(request.getExtraInfo().getFollowingTimes(), "疗效跟踪第几次不能为空");
        Asserts.notNull(request.getExtraInfo().getFollUpPlanId(), "随访计划id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"疗效跟踪(待推送)已处理过了");
    }
}
