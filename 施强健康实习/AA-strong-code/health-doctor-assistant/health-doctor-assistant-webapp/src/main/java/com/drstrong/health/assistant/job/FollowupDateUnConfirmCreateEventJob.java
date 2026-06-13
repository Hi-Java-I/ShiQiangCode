package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

@Slf4j
public class FollowupDateUnConfirmCreateEventJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startFollowupDateUnConfirmCreateEventJob")
    public ReturnT<String> startFollowupDateUnConfirmCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, startFollowupDateUnConfirmCreateEventJob start.");
        startFollowupDateUnConfirmCreateEventHandler();
        XxlJobHelper.log("xxl-job, startFollowupDateUnConfirmCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startFollowupDateUnConfirmCreateEventHandler() {
        try {
            LocalDate localDate = LocalDate.now().minusDays(1);
            workOrderTaskService.followupDateUnConfirmCreateEvent(localDate);
        } catch (Exception e) {
            XxlJobHelper.handleFail("复诊日期未确认定时任务异常，请查看日志并处理");
            log.error("startFollowupDateUnConfirmCreateEventHandler fail", e);
        }
    }

}
