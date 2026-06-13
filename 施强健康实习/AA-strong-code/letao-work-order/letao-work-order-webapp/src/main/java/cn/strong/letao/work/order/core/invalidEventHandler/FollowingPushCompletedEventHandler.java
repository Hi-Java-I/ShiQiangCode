package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.FollowingPushCompletedEventReq;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;

/**
 * @author wangjie
 * 2023/2/8 15:57
 * 失效场景
 * 1.该阶段已填写完成
 * 2.该阶段状态为取消推送、不推送
 */
@Api("疗效跟踪(待推送)失效")
@Component
public class FollowingPushCompletedEventHandler extends InvalidCommonEventHandler<FollowingPushCompletedEventReq,Object> {

    @Override
    public FollowingPushCompletedEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,FollowingPushCompletedEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<FollowingPushCompletedEventReq, Object> event) {
        checkParam(event);
        FollowingPushCompletedEventReq request=event.request();
        //待处理，处理中的工单失效
        dealInvalidWorkOrder(request);
    }

    private void dealInvalidWorkOrder(FollowingPushCompletedEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.eq("business_type", WorkOrderBusinessType.FOLLOWING_PUSH.getCode());
        queryWrapper.in("state",globalCommonEventHandler.getAllocatePendingState());
        queryWrapper.eq("extra_info->'$.follUpPlanId'",request.getFollUpPlanId());
        queryWrapper.eq("extra_info->'$.followingTimes'",request.getFollowingTimes());
        WorkorderInfo workOrderInfo=workorderInfoService.getOne(queryWrapper);
        if(workOrderInfo==null){
            return;
        }
        Integer beforeState = workOrderInfo.getState();
        //失效
        updateWorkOrderInfo(workOrderInfo, SecondStateEnum.CONDITION_INVALID.getCode());
        saveInvalidWorkOrderProcess(workOrderInfo, WorkOrderEventType.FOLLOWING_PUSH_COMPLETED_EVENT.getCode(), beforeState);
        eventRecordService.saveEventRecord(workOrderInfo, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, request.getReason());
    }

    private void checkParam(WorkOrderEvent<FollowingPushCompletedEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        FollowingPushCompletedEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getFollUpPlanId(),"随访计划id不能为空");
        Asserts.notNull(request.getFollowingTimes(),"疗效跟踪次数不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }
}
