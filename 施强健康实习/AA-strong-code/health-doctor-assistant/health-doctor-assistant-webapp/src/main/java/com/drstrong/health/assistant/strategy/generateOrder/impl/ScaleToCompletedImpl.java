package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/2/11
 */
@Slf4j
@Component("ScaleToCompletedGenerateOrder")
public class ScaleToCompletedImpl extends GenerateOrderParent implements IGenerateOrderStrategy {
    @Override
    public Result<Void> generateOrder(GenerateOrderRequest request) {
        log.info("量表未填写，工单推送：{}",request);
        //线下 有随访
        if (request.getBusinessId().contains(DoctorAssistantConstant.OFFLINE_PRES_PREF)){
            if (!checkManualFollow(request.getAlternateField())) {//如果没有随访计划
                log.warn(" 医助未手动创建随访计划:[businessId-{}{}]", request.getDoctorId(),request.getBusinessId());
                return Result.failed(request.getDoctorId() + " 医助未手动创建随访计划" + request.getBusinessId());
            }
        }else if (!request.getBusinessId().contains(DoctorAssistantConstant.OFFLINE_PRES_PREF)
                && (request.getBusinessId().contains(DoctorAssistantConstant.ONLINE_PRES_PREF)
                || request.getBusinessId().contains(DoctorAssistantConstant.HEALTH_PRES_PREF))){
            //线上应该满足医生在白名单和有随访                             有随访
            if (checkDoctorWhiteListAndBindByEvent(request.getDoctorId(), request.getEventId()) ||(!checkDoctorWhiteListAndBindByEvent(request.getDoctorId(), request.getEventId()) && !checkManualFollow(request.getAlternateField())) ) {
                //线上应该满足医生在白名单和有随访
                log.warn(" 医助已取消随访计划:[businessId-{}{}]", request.getBusinessId(),request.getDoctorId());
                return Result.failed(request.getDoctorId() + " 医助已取消随访计划" + request.getBusinessId());
            }
        }else {
            return Result.failed(request.getDoctorId() + " 不是处方相关量表" + request.getBusinessId());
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
        Long orderId = createOrder(request).getId();
        return Result.success();
    }
}
