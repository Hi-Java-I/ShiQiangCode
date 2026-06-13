package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public class FollowUpRemindDealBeforeNoEffectJob {


    @Autowired
    IWorkOrderService workOrderService;

    @XxlJob("startFollowUpRemindDealBeforeNoEffect")
    public ReturnT<String> startFollowUpRemindDealBeforeNoEffect(String param) {
        XxlJobHelper.log("xxl-job, startFollowUpRemindDealBeforeNoEffectHandler start.");
        startFollowUpRemindDealBeforeNoEffectHandler();
        XxlJobHelper.log("xxl-job, startFollowUpRemindDealBeforeNoEffectHandler end.");
        return ReturnT.SUCCESS;
    }

    private void startFollowUpRemindDealBeforeNoEffectHandler() {
        log.info("startFollowUpRemindDealBeforeNoEffectHandler---start---->");
        try {
            workOrderService.startFollowUpRemindDealBeforeNoEffect(null,null);
        } catch (Exception e) {
            log.error("startFollowUpRemindDealBeforeNoEffectHandler fail", e);
        }
        log.info("startFollowUpRemindDealBeforeNoEffectHandler---end---->");
    }

}
