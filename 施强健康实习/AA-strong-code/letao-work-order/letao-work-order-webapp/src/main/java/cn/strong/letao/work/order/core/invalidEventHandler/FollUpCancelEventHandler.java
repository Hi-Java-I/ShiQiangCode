package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.FollUpEventReq;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author wangjie
 */
@Api("随访计划取消事件处理器")
@Component
public class FollUpCancelEventHandler extends InvalidCommonEventHandler<FollUpEventReq, Object> {

    @Override
    public FollUpEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, FollUpEventReq.class);
    }

    /**
     * 随访计划取消
     * 1. 待分配，待处理，随访计划id相同 的疗效跟踪(待推送,待跟进)工单失效
     * 2. 待分配，待处理，随访计划id相同，随访重合消失 的随访工单失效
     * 3. 待分配,待处理，随访计划id相同 的复诊提醒工单失效
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<FollUpEventReq, Object> event) {
        checkParam(event);
        FollUpEventReq request = event.request();
        //失效工单
        List<WorkorderInfo> invalidWorkOrderList = workorderInfoService.getWorkOrderByFollUpPlanId(request.getFollUpPlanId(),
                globalCommonEventHandler.getNoCompleteState(), getBusinessType());
        if(CollectionUtils.isEmpty(invalidWorkOrderList)){
            return;
        }
        //随访计划重合，对应的工单不失效  排除随访工单
        if(request.getIsRepeat()==1){
            invalidWorkOrderList=invalidWorkOrderList.stream().filter(info-> !WorkOrderBusinessType.FOLLOW_UP_CONFIRM.getCode().equals(info.getBusinessType())).collect(Collectors.toList());
        }
        assistantCommonInvalidDeal(invalidWorkOrderList,WorkOrderEventType.FOLL_UP_CANCEL_EVENT);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(invalidWorkOrderList, request.getReason()));
    }

    private Set<Integer> getBusinessType() {
        Set<Integer> invalidBusinessType=new HashSet<>();
        invalidBusinessType.add(WorkOrderBusinessType.FOLLOW_UP_CONFIRM.getCode());
        invalidBusinessType.add(WorkOrderBusinessType.FOLLOWING.getCode());
        invalidBusinessType.add(WorkOrderBusinessType.REMINDER.getCode());
        invalidBusinessType.add(WorkOrderBusinessType.FOLLOWING_PUSH.getCode());
        invalidBusinessType.add(WorkOrderBusinessType.FOLLOWING_FOLLOW.getCode());
        return invalidBusinessType;
    }

    private void checkParam(WorkOrderEvent<FollUpEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        FollUpEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getFollUpPlanId(),"随访id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }
}
