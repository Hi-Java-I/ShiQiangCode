package cn.strong.letao.work.order.job;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

/**
 * 待处理和进行中超时任务
 *
 * @author Mars
 * @date 2024/6/27 16:51
 */
@Component
@Slf4j
public class PendingAndDoingOverDueJob {

    private static final Set<Integer> OVERDUE_STATES = Sets.newHashSet(WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode());

    @Resource
    private WorkOrderService workOrderService;

    @XxlJob("pendingAndDoingOverDueJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("start pendingAndDoingOverDueJob, swTraceId={}, param={}", TraceContext.traceId(), param);

        OverdueEventReq overdueEventReq = new OverdueEventReq();
        overdueEventReq.setEventName("toBePayOverdueEvent");
        overdueEventReq.setType(WorkOrderType.BD_REPLY.getCode());
        overdueEventReq.setStates(OVERDUE_STATES);
        overdueEventReq.setBusinessType(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
        JSONObject jsonObject = JSON.parseObject(JsonUtils.toJSONString(overdueEventReq));
        workOrderService.eventHandler(jsonObject);
        return ReturnT.SUCCESS;
    }

}
