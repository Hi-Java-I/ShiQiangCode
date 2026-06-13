package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.UnableDealEventReq;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author wangjie
 */
@Api("无法处理事件处理器")
@Component
public class UnableDealEventHandler extends InvalidCommonEventHandler<UnableDealEventReq,Object>{
    @Override
    public UnableDealEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,UnableDealEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<UnableDealEventReq, Object> event) {
        checkParam(event);
        WorkorderInfo workorderInfo=workorderInfoService.getById(event.request().getWorkOrderId());
        Asserts.notNull(workorderInfo,"工单不存在");
        Integer beforeState = workorderInfo.getState();
        updateWorkOrderInfo(workorderInfo, SecondStateEnum.CONDITION_INVALID.getCode());
        saveInvalidWorkOrderProcess(workorderInfo, WorkOrderEventType.UNABLE_DEAL_EVENT.getCode(), beforeState);
        //完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workorderInfo, MsgStatusEnum.FINISHED.getCode());
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, event.request().getReason());
    }

    private void checkParam(WorkOrderEvent<UnableDealEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        UnableDealEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getWorkOrderId(),"工单id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }
}
