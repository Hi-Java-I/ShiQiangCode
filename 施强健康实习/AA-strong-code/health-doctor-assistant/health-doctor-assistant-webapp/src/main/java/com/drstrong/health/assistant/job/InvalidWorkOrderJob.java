package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


@Slf4j
public class InvalidWorkOrderJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startInvalidWorkOrderJob")
    public ReturnT<String> startInvalidWorkOrderJob(String param) {
        try {
            workOrderTaskService.invalidWorkOrder();
        } catch (Exception e) {
            log.error("startInvalidWorkOrderHandler fail", e);
        }
        return ReturnT.SUCCESS;
    }

}
