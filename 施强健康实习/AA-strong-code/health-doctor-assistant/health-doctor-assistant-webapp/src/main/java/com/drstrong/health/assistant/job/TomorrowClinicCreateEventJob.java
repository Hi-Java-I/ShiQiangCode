package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public class TomorrowClinicCreateEventJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startTomorrowClinicCreateEventJob")
    public ReturnT<String> startTomorrowClinicCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, startTomorrowClinicCreateEventJob start.");
        startTomorrowClinicCreateEventHandler();
        XxlJobHelper.log("xxl-job, startTomorrowClinicCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startTomorrowClinicCreateEventHandler() {
        try {
            workOrderTaskService.createTomorrowClinicCreateEvent();
        } catch (Exception e) {
            XxlJobHelper.handleFail("明日就诊工单定时任务异常，请查看日志并处理");
            log.error("startTomorrowClinicCreateEventHandler fail", e);
        }
    }

}
