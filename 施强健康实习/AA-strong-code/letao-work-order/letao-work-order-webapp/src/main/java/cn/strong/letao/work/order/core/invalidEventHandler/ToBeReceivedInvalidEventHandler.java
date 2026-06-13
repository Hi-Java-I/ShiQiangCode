package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.ToBeReceivedCreateEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.ToBeReceivedInvalidEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * @author wangjie
 */
@Api("待接诊失效")
@Component
public class ToBeReceivedInvalidEventHandler extends InvalidCommonEventHandler<ToBeReceivedInvalidEventReq,Object>{
    @Resource
    ToBeReceivedCreateEventHandler toBeReceivedCreateEventHandler;


    @Override
    public ToBeReceivedInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,ToBeReceivedInvalidEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<ToBeReceivedInvalidEventReq, Object> event) {
        checkParam(event);
        ToBeReceivedInvalidEventReq request=event.request();
        //待接诊失效
        WorkorderInfo workorderInfo=toBeReceivedCreateEventHandler.queryToBeReceived(request.getUcDoctorId(),request.getUcPatientId(),
                globalCommonEventHandler.getNoCompleteState());
        if(workorderInfo==null){
            return;
        }
        //处理中失效
        if(WorkOrderState.DOING.getCode().equals(workorderInfo.getState())){
            globalCommonEventHandler.dealDoingInvalidBatch(Collections.singletonList(workorderInfo));
            eventRecordService.saveEventRecord(workorderInfo, getEventType(workorderInfo), event.request().getReason());
            return;
        }
        Integer beforeState = workorderInfo.getState();
        updateWorkOrderInfo(workorderInfo, SecondStateEnum.CONDITION_INVALID.getCode());
        saveInvalidWorkOrderProcess(workorderInfo, WorkOrderEventType.TO_BE_RECEIVED_INVALID_EVENT.getCode(), beforeState);
        eventRecordService.saveEventRecord(workorderInfo, getEventType(workorderInfo), event.request().getReason());
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
    }

    private void checkParam(WorkOrderEvent<ToBeReceivedInvalidEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        ToBeReceivedInvalidEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getUcPatientId(),"用户中心患者id不能为空");
        Asserts.notNull(request.getUcDoctorId(),"用户中心医生id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }

    /**
     * 健管工单是自动完成，BD工单失效
     * @param workorderInfo
     * @return
     */
    private BuriedPointEventType getEventType(WorkorderInfo workorderInfo) {
        if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            return BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT;
        }
        return BuriedPointEventType.WORK_ORDER_INVALID_EVENT;
    }
}
