package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IAdScheduleThemeService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public class ClearPastScheduleUnReadCountJob {

    @Autowired
    private IAdScheduleThemeService scheduleThemeService;

    @XxlJob("startClearPastScheduleUnReadCount")
    public ReturnT<String> startClearPastScheduleUnReadCount(String param) {
        XxlJobHelper.log("xxl-job, clearPastScheduleUnReadCount start.");
        startClearPastScheduleUnReadCountHandler();
        XxlJobHelper.log("xxl-job, clearPastScheduleUnReadCount end.");
        return ReturnT.SUCCESS;
    }

    private void startClearPastScheduleUnReadCountHandler() {
        log.info("clearPastScheduleUnReadCount---start---->");
        try {
            scheduleThemeService.clearPastScheduleUnReadCount();
        } catch (Exception e) {
            log.error("clearPastScheduleUnReadCount fail", e);
        }
        log.info("clearPastScheduleUnReadCount---end---->");
    }
}
