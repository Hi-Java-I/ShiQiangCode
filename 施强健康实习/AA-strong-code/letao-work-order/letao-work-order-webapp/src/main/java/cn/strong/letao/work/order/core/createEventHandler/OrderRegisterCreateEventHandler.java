package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.invalidEventHandler.OrderRegisterInvalidEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.OrderRegisterCreateEventReq;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author wangjie
 */
@Api("预约挂号创建")
@Component
@Slf4j
public class OrderRegisterCreateEventHandler extends CreateEventHandler<OrderRegisterCreateEventReq,Object>{

    @Resource
    OrderRegisterInvalidEventHandler orderRegisterInvalidEventHandler;

    @Override
    public OrderRegisterCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,OrderRegisterCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<OrderRegisterCreateEventReq, Object> event) {
        checkParam(event);
        OrderRegisterCreateEventReq requestDto=event.request();
        //生成工单
        WorkorderInfo workOrderInfo=createHealthWorkOrder(WorkOrderBusinessType.ORDER_REGISTER.getCode(),requestDto.getSource(),requestDto.getTitle(),
                requestDto.getPriority(),requestDto.getRemark(),requestDto.getExtraInfo(),requestDto.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(event.request().getContent()),
                WorkOrderEventType.ORDER_REGISTER_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workOrderInfo, requestDto.getReason());
    }

    private void checkParam(WorkOrderEvent<OrderRegisterCreateEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        OrderRegisterCreateEventReq request=event.request();
        Asserts.notNull(event.request(),"参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.notNull(request.getExtraInfo().getOrderNumber(), "预约编号不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"预约挂号工单创建已经处理过了");
        WorkorderInfo workorderInfo=orderRegisterInvalidEventHandler.queryByOrderNumber(request.getExtraInfo().getOrderNumber());
        Asserts.isNull(workorderInfo,"预约编号为:["+request.getExtraInfo().getOrderNumber()+"]的工单已存在");
    }
}
