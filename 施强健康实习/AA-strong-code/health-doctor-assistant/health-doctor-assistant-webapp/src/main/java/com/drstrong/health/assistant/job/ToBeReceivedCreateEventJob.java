package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


@Slf4j
public class ToBeReceivedCreateEventJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startToBeReceivedCreateEventJob")
    public ReturnT<String> startToBeReceivedCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, startToBeReceivedCreateEventJob start.");
        startToBeReceivedCreateEventHandler();
        XxlJobHelper.log("xxl-job, startToBeReceivedCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startToBeReceivedCreateEventHandler() {
        try {
            workOrderTaskService.createToBeReceivedCreateEvent();
        } catch (Exception e) {
            log.error("startToBeReceivedCreateEventHandler fail", e);
        }
    }
}
