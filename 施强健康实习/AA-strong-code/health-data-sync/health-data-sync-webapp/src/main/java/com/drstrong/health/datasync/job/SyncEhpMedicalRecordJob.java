package com.drstrong.health.datasync.job;

import com.drstrong.health.datasync.service.ehp.MedicalRecordService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class SyncEhpMedicalRecordJob {

    @Autowired
    private MedicalRecordService medicalRecordService;

    public ReturnT<String> syncEhpMedicalRecordJob() {
        log.info("syncEhpMedicalRecordJob start.");
        try {
            medicalRecordService.syncEhpMedicalRecordToHaiNan();
        } catch (Exception e) {
            log.error("SyncEhpMedicalRecordJob fail", e);
        }
        log.info("syncEhpMedicalRecordJob end.");
        return ReturnT.SUCCESS;
    }
}
