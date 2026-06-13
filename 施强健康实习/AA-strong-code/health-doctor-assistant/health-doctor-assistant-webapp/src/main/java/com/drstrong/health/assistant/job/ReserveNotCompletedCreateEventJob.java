package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public class ReserveNotCompletedCreateEventJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startReserveNotCompletedCreateEventJob")
    public ReturnT<String> startReserveNotCompletedCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, reserveNotCompletedCreateEventJob start.");
        startReserveNotCompletedCreateEventHandler();
        XxlJobHelper.log("xxl-job, reserveNotCompletedCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startReserveNotCompletedCreateEventHandler() {
        try {
            workOrderTaskService.createReserveNotCompletedCreateEvent();
        } catch (Exception e) {
            XxlJobHelper.handleFail("预约未完成工单定时任务异常，请查看日志并处理");
            log.error("startReserveNotCompletedCreateEventHandler fail", e);
        }
    }

}
