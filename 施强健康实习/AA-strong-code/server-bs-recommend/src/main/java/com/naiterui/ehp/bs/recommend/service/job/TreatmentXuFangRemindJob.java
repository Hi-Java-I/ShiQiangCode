package com.naiterui.ehp.bs.recommend.service.job;

import com.naiterui.ehp.bs.recommend.service.IMedicationCyclePlanService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/8/12 19:27
 * @ClassName: TreatmentXuFangRemindJob
 * @Description : 【续方提醒】患者待办定时任务
 */
@Component
@Slf4j
public class TreatmentXuFangRemindJob {

    @Resource
    private IMedicationCyclePlanService medicationCyclePlanService;

    /**
     * 生成【续方提醒】患者待办
     *
     * @return
     */
    @XxlJob("createXuFangRemindPatientBacklog")
    public ReturnT<String> createXuFangRemindPatientBacklog(String param) {
        XxlJobHelper.log("xxl-job, createXuFangRemindPatientBacklog start.");
        log.info("start running createXuFangRemindPatientBacklog task");
        medicationCyclePlanService.createXuFangRemindPatientBacklog(param);
        log.info("end running createXuFangRemindPatientBacklog task");
        XxlJobHelper.log("xxl-job, createXuFangRemindPatientBacklog end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 失效【续方提醒】患者待办
     *
     * @return
     */
    @XxlJob("invalidXuFangRemindPatientBacklog")
    public ReturnT<String> invalidXuFangRemindPatientBacklog(String param) {
        XxlJobHelper.log("xxl-job, invalidXuFangRemindPatientBacklog start.");
        log.info("start running invalidXuFangRemindPatientBacklog task");
        medicationCyclePlanService.invalidXuFangRemindPatientBacklog(param);
        log.info("end running invalidXuFangRemindPatientBacklog task");
        XxlJobHelper.log("xxl-job, invalidXuFangRemindPatientBacklog end.");
        return ReturnT.SUCCESS;
    }
}
