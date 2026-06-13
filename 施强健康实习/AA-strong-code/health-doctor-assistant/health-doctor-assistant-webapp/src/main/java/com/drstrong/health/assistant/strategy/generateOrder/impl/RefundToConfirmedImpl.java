package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author lilinqian
 */
@Slf4j
@Component("RefundToConfirmedGenerateOrder")
public class RefundToConfirmedImpl extends GenerateOrderParent implements IGenerateOrderStrategy {
    @Override
    public Result<Void> generateOrder(GenerateOrderRequest request) {
            //不在白名单 true
        if (checkDoctorWhiteListAndBind(request.getDoctorId()) ||(!checkDoctorWhiteListAndBind(request.getDoctorId()) && !checkManualFollow(request.getBusinessId())) ) {
            log.warn("白名单内没有该医生&未绑定销售或可用销售医助:[doctorId-{}] & 医助未手动创建随访计划:[businessId-{}]", request.getDoctorId(),request.getBusinessId());
            return Result.failed(request.getDoctorId() + "不在白名单内&未绑定销售或可用销售医助 & 医助未手动创建随访计划" + request.getBusinessId());
        }

        if (checkEventUsable(request)) {
            log.warn("根据事件规则id:[{}]查询不到对应启用的事件规则", request.getEventId());
            return Result.failed("未查询到对应启用的事件规则");
        }

        //获取否存在工单
        DaWorkOrderEntity order = getWorkOrder(request);
        if (order != null) {
            log.warn("同类工单已存在:[{}]", order);
            return Result.failed("同类工单已存在");
        }
         createOrder(request);
        return Result.success();
    }

}
