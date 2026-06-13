package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public class OpenReservationCreateEventJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startOpenReservationCreateEventJob")
    public ReturnT<String> startOpenReservationCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, startOpenReservationCreateEventJob start.");
        startOpenReservationCreateEventHandler();
        XxlJobHelper.log("xxl-job, startOpenReservationCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startOpenReservationCreateEventHandler() {
        try {
            workOrderTaskService.createOpenReservationCreateEvent();
        } catch (Exception e) {
            XxlJobHelper.handleFail("开通预约工单定时任务异常，请查看日志并处理");
            log.error("startOpenReservationCreateEventHandler fail", e);
        }
    }

}
