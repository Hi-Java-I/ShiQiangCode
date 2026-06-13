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
import cn.strong.letao.work.order.model.request.create.FollowingReplyEventReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Api("疗效跟踪回复事件处理器")
@Component
@Slf4j
public class FollowingReplyEventHandler extends CreateEventHandler<FollowingReplyEventReq,Object>{

    @Override
    public FollowingReplyEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, FollowingReplyEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<FollowingReplyEventReq, Object> event) {
        checkFollowingParam(event);
        FollowingReplyEventReq requestDto=event.request();
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(requestDto.getRequestId()),"疗效跟踪工单创建已经处理过了");
        //生成工单
        WorkorderInfo workorderInfo=createHealthWorkOrder(WorkOrderBusinessType.FOLLOWING.getCode(),requestDto.getSource(),requestDto.getTitle(),
                requestDto.getPriority(),requestDto.getRemark(),requestDto.getExtraInfo(),requestDto.getRequestId());
        //工单流程
        saveWorkOrderProcess(workorderInfo, addWorkOrderLog(requestDto.getContent()), WorkOrderEventType.FOLLOWING_REPLY_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        event.response(workorderInfo.getId());
        //查询相同随访计划，待分配，待处理的疗效工单失效，处理中工单-增加失效标记
        List<WorkorderInfo> workorderInfoList= workorderInfoService.getWorkOrderByFollUpPlanId(requestDto.getExtraInfo().getFollUpPlanId(),
                globalCommonEventHandler.getNoCompleteState(),WorkOrderBusinessType.FOLLOWING.getCode());
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        //过滤工单自己
        List<WorkorderInfo> invalidWorkorderInfoList=workorderInfoList.stream().filter(info-> !info.getId().equals(workorderInfo.getId())).collect(Collectors.toList());
        //失效工单列表
        List<WorkorderInfo> invalidList=invalidWorkorderInfoList.stream().filter(info->!WorkOrderState.DOING.getCode().equals(info.getState())).collect(Collectors.toList());
        globalCommonEventHandler.invalidWorkOrderBatch(invalidList,SecondStateEnum.CONDITION_INVALID.getCode(),WorkOrderEventType.FOLLOWING_REPLY_EVENT);
        //处理中失效
        List<WorkorderInfo> doingInvalidList=invalidWorkorderInfoList.stream().filter(info->WorkOrderState.DOING.getCode().equals(info.getState())).collect(Collectors.toList());
        globalCommonEventHandler.dealDoingInvalidBatch(doingInvalidList);
        // 触发埋点事件
        savePointEvent(workorderInfo, requestDto.getReason());
    }

    private void checkFollowingParam(WorkOrderEvent<FollowingReplyEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        FollowingReplyEventReq request = event.request();
        Asserts.notNull(request,"事件不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "患者信息不能为空");
    }
}
