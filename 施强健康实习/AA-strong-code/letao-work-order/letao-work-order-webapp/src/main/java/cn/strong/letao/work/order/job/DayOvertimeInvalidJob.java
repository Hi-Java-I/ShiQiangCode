package cn.strong.letao.work.order.job;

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
 * 一天超时失效定时任务 1分钟定时任务
 */
@Component
@Slf4j
@RefreshScope
public class DayOvertimeInvalidJob {
    /**
     * 失效时间(24小时)
     */
    @Value("${work.order.day.invalid.time:24}")
    private Integer invalidTime;

    @Resource
    private WorkOrderService workOrderService;

    @XxlJob("dayOvertimeInvalidJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("start dayOvertimeInvalidJob, swTraceId={}, param={}", TraceContext.traceId(), param);

        OvertimeInvalidReq overtimeInvalidReq = new OvertimeInvalidReq();
        overtimeInvalidReq.setInvalidTime(invalidTime);
        overtimeInvalidReq.setEventName("overtimeInvalidEvent");
        overtimeInvalidReq.setType(WorkOrderType.BD_REPLY.getCode());
        overtimeInvalidReq.setBusinessTypes(getInvalidBusinessTypeSet());
        overtimeInvalidReq.setStates(getInvalidStateSet());

        JSONObject jsonObject = JSON.parseObject(JsonUtils.toJSONString(overtimeInvalidReq));
        workOrderService.eventHandler(jsonObject);
        return ReturnT.SUCCESS;
    }

    private Set<Integer> getInvalidStateSet() {
        Set<Integer> stateSet = Sets.newHashSet();
        stateSet.add(WorkOrderState.PENDING.getCode());
        stateSet.add(WorkOrderState.DOING.getCode());
        return stateSet;
    }

    private Set<Integer> getInvalidBusinessTypeSet() {
        Set<Integer> businessType = Sets.newHashSet();
        businessType.add(WorkOrderBusinessType.TOMORROW_CLINIC.getCode());
        businessType.add(WorkOrderBusinessType.PHONE_CONSULT.getCode());
        return businessType;
    }

}
