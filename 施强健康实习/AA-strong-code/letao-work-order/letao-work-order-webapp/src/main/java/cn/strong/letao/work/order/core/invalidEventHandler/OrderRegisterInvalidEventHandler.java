package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.OrderRegisterInvalidEventReq;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

/**
 * @author wj
 */
@Api("预约挂号失效处理器")
@Component
public class OrderRegisterInvalidEventHandler extends InvalidCommonEventHandler<OrderRegisterInvalidEventReq,Object>{
    @Override
    public OrderRegisterInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,OrderRegisterInvalidEventReq.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(WorkOrderEvent<OrderRegisterInvalidEventReq, Object> event) {
        checkParam(event);
        WorkorderInfo workorderInfo=queryByOrderNumber(event.request().getOrderNumber());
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
        saveInvalidWorkOrderProcess(workorderInfo,WorkOrderEventType.ORDER_REGISTER_INVALID_EVENT.getCode(), beforeState);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, event.request().getReason());
    }


    public WorkorderInfo queryByOrderNumber(String orderNumber) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("business_type", WorkOrderBusinessType.ORDER_REGISTER.getCode());
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("extra_info->'$.orderNumber'", orderNumber);
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<OrderRegisterInvalidEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        OrderRegisterInvalidEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getOrderNumber(),"预约编号不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }
}
