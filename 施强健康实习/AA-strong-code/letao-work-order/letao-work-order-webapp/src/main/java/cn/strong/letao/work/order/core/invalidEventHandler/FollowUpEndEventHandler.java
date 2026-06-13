package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.RefundCreateEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.FollowUpEndEventReq;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * @author wangjie
 */
@Api("随访计划结束/取消事件处理器")
@Component
public class FollowUpEndEventHandler extends InvalidCommonEventHandler<FollowUpEndEventReq,Object>{

    @Resource
    RefundCreateEventHandler refundCreateEventHandler;

    @Override
    public FollowUpEndEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,FollowUpEndEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<FollowUpEndEventReq, Object> event) {
        checkParam(event);
        FollowUpEndEventReq request=event.request();
        //查询退款工单
        WorkorderInfo workorderInfo = refundCreateEventHandler.getWorkOrderBySerialNumber(request.getSerialNumber());
        if(workorderInfo==null){
            return;
        }
        //处理中失效
        if(WorkOrderState.DOING.getCode().equals(workorderInfo.getState())){
            globalCommonEventHandler.dealDoingInvalidBatch(Collections.singletonList(workorderInfo));
            return;
        }
        Integer beforeState = workorderInfo.getState();
        //失效
        updateWorkOrderInfo(workorderInfo, SecondStateEnum.CONDITION_INVALID.getCode());
        saveInvalidWorkOrderProcess(workorderInfo, WorkOrderEventType.FOLLOW_UP_END_EVENT.getCode(), beforeState);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, request.getReason());
    }

    private void checkParam(WorkOrderEvent<FollowUpEndEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        FollowUpEndEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getSerialNumber(),"处方编号不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }
}
