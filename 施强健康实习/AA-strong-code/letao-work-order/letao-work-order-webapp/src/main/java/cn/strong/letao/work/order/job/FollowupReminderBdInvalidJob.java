package cn.strong.letao.work.order.job;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.model.request.invalid.FollowupReminderBdInvalidEventReq;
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

/**
 * 第二天0点，BD仍未完成，工单失效
 * 第二天0点，BD部分完成，工单失效
 * 
 * @author Mars
 * @date 2024/7/12 10:00
 */
@Component
@Slf4j
@RefreshScope
public class FollowupReminderBdInvalidJob {
    @Resource
    private WorkOrderService workOrderService;

    @Value("${work.order.followupReminder.bdPrevHours:40}")
    private Integer bdPrevHours;


    @XxlJob("followupReminderBdInvalidJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("start followupReminderBdInvalidJob, swTraceId={}, param={}", TraceContext.traceId(), param);
        FollowupReminderBdInvalidEventReq followupReminderBdInvalidEventReq = new FollowupReminderBdInvalidEventReq();
        followupReminderBdInvalidEventReq.setEventName("followupReminderBdInvalidEvent");
        followupReminderBdInvalidEventReq.setPrevHours(bdPrevHours);
        JSONObject paramJ = JSON.parseObject(JsonUtils.toJSONString(followupReminderBdInvalidEventReq));
        workOrderService.eventHandler(paramJ);
        return ReturnT.SUCCESS;
    }
}
