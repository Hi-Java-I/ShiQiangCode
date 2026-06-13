package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.base.Result;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.SignForCreateEventReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @ClassName: SignForAssistantCompleteEventHandler
 * @Description: 监管签收完成
 * @Author: yaofeng
 * @create: 2024-07-22 14:33
 **/
@Api("签收完成")
@Component
@Slf4j
public class SignForAssistantCompleteEventHandler extends BaseCompleteEventHandler<SignForCreateEventReq, Object> {

    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public SignForCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, SignForCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<SignForCreateEventReq, Object> event) {
        this.checkParam(event);
        SignForCreateEventReq request = event.request();
        log.info("receive orderSn={}",request.getExtraInfo().getOrderSn());
        WorkorderInfo workorderInfo = workorderInfoService.getWorkOrderByOrderSn(request.getExtraInfo().getOrderSn(), WorkOrderBusinessType.SIGN_FOR.getCode(), WorkOrderType.DA_FOLLOW.getCode());
        if (Objects.isNull(workorderInfo)) {
            log.info("未查询到需要关闭的签收工单");
            event.response(Result.ok("未查询到需要关闭的签收工单"));
            return;
        }
        if (Objects.equals(workorderInfo.getState(),WorkOrderState.FINISHED.getCode())){
            log.info("工单已经完成,无需重复关闭");
            event.response(Result.ok("工单已经完成,无需重复关闭"));
            return;
        }
        log.info("query order sign for data={}", JSON.toJSONString(workorderInfo));
        //更新工单信息
        updateWorkOrderInfo(workorderInfo);
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, request);
        //完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workorderInfo, MsgStatusEnum.FINISHED.getCode());
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, request.getReason());
    }

    private void checkParam(WorkOrderEvent<SignForCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        SignForCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "签收工单参数不能为空");
        Asserts.notNull(request.getExtraInfo().getOrderSn(), "订单编号不能为空");
    }

    @Override
    void updateWorkOrderInfo(WorkorderInfo workorderInfo) {
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setState(WorkOrderState.FINISHED.getCode());
        update.setCompleteTime(LocalDateTime.now());
        update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());
        update.setSubState(globalCommonEventHandler.getSubStateJson(SecondStateEnum.RESOLVED.getCode()));
        workorderInfoService.updateById(update);
    }

    private void saveWorkOrderProcess(WorkorderInfo workorderInfo, SignForCreateEventReq request) {
        WorkOrderContent workOrderContent = getWorkOrderContent(request.getContent(), workorderInfo);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, workOrderContent, WorkOrderEventType.EFFECTIVENESS_COMPLETE_EVENT, WorkOrderState.FINISHED, ProcessTitleConstant.BD_OTHER_COMPLETE);
    }
}
