package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

@Slf4j
public class SupplementMedicalRecordCreateEventJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startSupplementMedicalRecordCreateEventJob")
    public ReturnT<String> startSupplementMedicalRecordCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, startSupplementMedicalRecordCreateEventJob start.");
        startSupplementMedicalRecordCreateEventHandler();
        XxlJobHelper.log("xxl-job, startSupplementMedicalRecordCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startSupplementMedicalRecordCreateEventHandler() {
        try {
            LocalDate localDate = LocalDate.now().minusDays(1);
            workOrderTaskService.supplementMedicalRecordCreateEvent(localDate);
        } catch (Exception e) {
            XxlJobHelper.handleFail("健管补充诊疗记录工单定时任务异常，请查看日志并处理");
            log.error("startSupplementMedicalRecordCreateEventHandler fail", e);
        }
    }

}
