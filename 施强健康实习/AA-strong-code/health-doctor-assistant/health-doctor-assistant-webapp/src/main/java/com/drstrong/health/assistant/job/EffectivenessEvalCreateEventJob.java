package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

@Slf4j
public class EffectivenessEvalCreateEventJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startEffectivenessEvalCreateEventJob")
    public ReturnT<String> startEffectivenessEvalCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, startEffectivenessEvalCreateEventJob start.");
        startEffectivenessEvalCreateEventHandler();
        XxlJobHelper.log("xxl-job, startEffectivenessEvalCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startEffectivenessEvalCreateEventHandler() {
        try {
            workOrderTaskService.effectivenessEvalCreateEvent();
        } catch (Exception e) {
            XxlJobHelper.handleFail("疗效判定定时任务异常，请查看日志并处理");
            log.error("startEffectivenessEvalCreateEventHandler fail", e);
        }
    }

}
