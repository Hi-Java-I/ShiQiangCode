package cn.strong.letao.work.order.job;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 工单过期定时任务 每天0.01分
 *
 */
@Component
@Slf4j
@RefreshScope
public class OverdueJob {

    @Resource
    WorkOrderService workOrderService;

    @XxlJob("overdueJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("start overdueJob, swTraceId={}, param={}", TraceContext.traceId(), param);

        OverdueEventReq overdueEventReq=new OverdueEventReq();
        overdueEventReq.setEventName("overdueEvent");
        JSONObject jsonObject = JSON.parseObject(JsonUtils.toJSONString(overdueEventReq));
        workOrderService.eventHandler(jsonObject);
        return ReturnT.SUCCESS;
    }

}
