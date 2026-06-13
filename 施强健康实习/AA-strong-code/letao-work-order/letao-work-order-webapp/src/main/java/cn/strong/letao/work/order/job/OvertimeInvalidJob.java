package cn.strong.letao.work.order.job;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.invalid.OvertimeInvalidReq;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

/**
 * 超时失效定时任务 1分钟定时任务
 */
@Component
@Slf4j
@RefreshScope
public class OvertimeInvalidJob {
    /**
     * 失效时间(48小时)
     */
    @Value("${work.order.event.invalid.time:48}")
    private Integer invalidTime;

    @Resource
    private WorkOrderService workOrderService;

    @Value("${letao.work-order.delFlag:false}")
    Boolean workOrderDelFlag;

    @XxlJob("overtimeInvalidJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("start overtimeInvalidJob, swTraceId={}, param={}", TraceContext.traceId(), param);

        OvertimeInvalidReq overtimeInvalidReq = new OvertimeInvalidReq();
        overtimeInvalidReq.setInvalidTime(invalidTime);
        overtimeInvalidReq.setEventName("overtimeInvalidEvent");
        overtimeInvalidReq.setStates(getInvalidStateSet());
        overtimeInvalidReq.setBusinessTypes(getInvalidBusinessTypeSet());
        overtimeInvalidReq.setTypes(getInvalidTypeSet());

        JSONObject jsonObject = JSON.parseObject(JsonUtils.toJSONString(overtimeInvalidReq));
        workOrderService.eventHandler(jsonObject);
        return ReturnT.SUCCESS;
    }

    private Set<Integer> getInvalidStateSet() {
        Set<Integer> stateSet = Sets.newHashSet();
//        stateSet.add(WorkOrderState.TO_BE_ALLOCATE.getCode());
        stateSet.add(WorkOrderState.PENDING.getCode());
        stateSet.add(WorkOrderState.DOING.getCode());
        return stateSet;
    }

    private Set<Integer> getInvalidBusinessTypeSet() {
        Set<Integer> businessType = Sets.newHashSet();
        businessType.add(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
        businessType.add(WorkOrderBusinessType.FOLLOW_UP_CONFIRM.getCode());
        businessType.add(WorkOrderBusinessType.FOLLOWING.getCode());
        businessType.add(WorkOrderBusinessType.TO_BE_PAY.getCode());
        businessType.add(WorkOrderBusinessType.WAIT_RECEIVE.getCode());
        businessType.add(WorkOrderBusinessType.REFUND.getCode());
        businessType.add(WorkOrderBusinessType.GUIDE_CONSULT.getCode());
        businessType.add(WorkOrderBusinessType.FOLLOWING_PUSH.getCode());
        businessType.add(WorkOrderBusinessType.FOLLOWING_FOLLOW.getCode());
        businessType.add(WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
        businessType.add(WorkOrderBusinessType.SIGN_FOR.getCode());
        businessType.add(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode());

        if (!BooleanUtil.isTrue(workOrderDelFlag)) {
            businessType.add(WorkOrderBusinessType.BUILD_RECORD.getCode());
            businessType.add(WorkOrderBusinessType.REMINDER.getCode());
            businessType.add(WorkOrderBusinessType.ORDER_REGISTER.getCode());
            businessType.add(WorkOrderBusinessType.RESERVE_MEDICAL_RECORD.getCode());
            businessType.add(WorkOrderBusinessType.RESERVE_NOT_COMPLETED.getCode());
            businessType.add(WorkOrderBusinessType.EFFECTIVENESS.getCode());
            businessType.add(WorkOrderBusinessType.PENDING_WHOLE_PATIENT_SERVICE.getCode());
        }
        return businessType;
    }

    private Set<Integer> getInvalidTypeSet() {
        Set<Integer> typeSet = Sets.newHashSet();
        typeSet.add(WorkOrderType.BD_REPLY.getCode());
//        typeSet.add(WorkOrderType.DA_FOLLOW.getCode());
        typeSet.add(WorkOrderType.AGENT.getCode());
        return typeSet;
    }
}
