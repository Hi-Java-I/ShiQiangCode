package com.drstrong.health.datasync.controller.ehp;


import com.drstrong.health.datasync.job.SyncEhpMedicalRecordJob;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zzw
 * @since 2022/11/11
 */
@RestController
@Slf4j
@RequestMapping("/inner/timedTask/dataSync")
public class XxlJobController {

    @Autowired
    private SyncEhpMedicalRecordJob syncEhpMedicalRecordJob;

    @RequestMapping("/syncEhpMedicalRecordJob")
    public ReturnT<String> syncEhpMedicalRecordJob() {
        return syncEhpMedicalRecordJob.syncEhpMedicalRecordJob();
    }

}
