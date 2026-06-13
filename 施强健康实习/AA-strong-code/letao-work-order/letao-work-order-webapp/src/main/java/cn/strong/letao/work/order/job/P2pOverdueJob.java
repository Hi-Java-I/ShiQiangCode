package cn.strong.letao.work.order.job;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;

/**
 * 点对点工单过期定时任务 每分钟执行一次
 */
@Component
@Slf4j
public class P2pOverdueJob {

    @Resource
    private WorkOrderService workOrderService;

    @XxlJob("p2pOverdueJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("start p2pOverdueJob, swTraceId={}, param={}", TraceContext.traceId(), param);

        OverdueEventReq overdueEventReq = new OverdueEventReq();
        overdueEventReq.setEventName("p2pOverdueEvent");
        overdueEventReq.setTenantId(TenantIdEnum.STRONG_INNER.getCode());
        JSONObject requestJ = JSON.parseObject(JsonUtils.toJSONString(overdueEventReq));

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        workOrderService.eventHandler(requestJ);
        stopWatch.stop();
        log.info("p2pOverdueJob耗时" + stopWatch.getTotalTimeSeconds() + "秒");

        return ReturnT.SUCCESS;
    }

}
