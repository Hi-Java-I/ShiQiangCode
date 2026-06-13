package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liping
 * @since 2022/11/28
 */
@Slf4j
public class CureReserveCreateEventJob {

    @Autowired
    private IWorkOrderService workOrderService;

    @XxlJob("startCureReserveCreateEventJob")
    public ReturnT<String> startCureReserveCreateEventJob() {
        XxlJobHelper.log("xxl-job, startReminderCreateEventJob start.");
        startCureReserveCreateEventHandler();
        XxlJobHelper.log("xxl-job, startReminderCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startCureReserveCreateEventHandler() {
        try {
            workOrderService.createCureReserveWorkOrder();
        } catch (Exception e) {
            log.error("startReminderCreateEventHandler fail", e);
        }
    }

}
