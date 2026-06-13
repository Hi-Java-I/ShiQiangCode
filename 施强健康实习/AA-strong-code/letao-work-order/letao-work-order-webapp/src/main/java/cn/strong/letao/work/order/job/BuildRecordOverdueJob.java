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
 * @author wangjie
 */
@Component
@Slf4j
@RefreshScope
public class BuildRecordOverdueJob {
    @Resource
    WorkOrderService workOrderService;

    @XxlJob("buildRecordOverdueJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("start buildRecordOverdueJob, swTraceId={}, param={}", TraceContext.traceId(), param);
        if (log.isInfoEnabled()) {
            log.info("buildRecordOverdueJob  start");
        }

        OverdueEventReq overdueEventReq=new OverdueEventReq();
        overdueEventReq.setEventName("buildRecordOverdueEvent");
        JSONObject jsonObject = JSON.parseObject(JsonUtils.toJSONString(overdueEventReq));
        workOrderService.eventHandler(jsonObject);
        return ReturnT.SUCCESS;
    }
}
