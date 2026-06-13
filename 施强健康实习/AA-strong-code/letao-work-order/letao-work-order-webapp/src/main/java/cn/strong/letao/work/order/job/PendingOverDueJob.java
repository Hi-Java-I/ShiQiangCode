package cn.strong.letao.work.order.job;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Set;

/**
 * 待支付工单，处理工单过期
 * @author wangjie
 */
@Component
@Slf4j
@RefreshScope
public class PendingOverDueJob {
    @Resource
    WorkOrderService workOrderService;
    @Value("${work.order.toBePay.timeoutTime:2}")
    private Integer timeoutTime;
    @Value("${work.order.renewal.timeoutTime:180}")
    private Integer renewalTimeoutTime;

    @XxlJob("toBePayOverDueJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("start toBePayOverDueJob, swTraceId={}, param={}", TraceContext.traceId(), param);

        OverdueEventReq overdueEventReq = new OverdueEventReq();
        overdueEventReq.setEventName("toBePayOverdueEvent");
        overdueEventReq.setNoDealMinute(timeoutTime);
        overdueEventReq.setRenewalNoDealMinute(renewalTimeoutTime);
        overdueEventReq.setState(WorkOrderState.PENDING.getCode());
        overdueEventReq.setBusinessTypes(overdueBusinessTypeSet());
        overdueEventReq.setTypes(getBdTypeSet());
        JSONObject jsonObject = JSON.parseObject(JsonUtils.toJSONString(overdueEventReq));
        workOrderService.eventHandler(jsonObject);
        return ReturnT.SUCCESS;
    }

    private Set<Integer> overdueBusinessTypeSet() {
        Set<Integer> overdueSet=new HashSet<>();
        overdueSet.add(WorkOrderBusinessType.TO_BE_PAY.getCode());
        overdueSet.add(WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
        overdueSet.add(WorkOrderBusinessType.SIGN_FOR.getCode());
        return overdueSet;
    }

    private Set<Integer> getBdTypeSet() {
        Set<Integer> typeSet=new HashSet<>();
        typeSet.add(WorkOrderType.BD_REPLY.getCode());
        typeSet.add(WorkOrderType.AGENT.getCode());
        return typeSet;
    }
}
