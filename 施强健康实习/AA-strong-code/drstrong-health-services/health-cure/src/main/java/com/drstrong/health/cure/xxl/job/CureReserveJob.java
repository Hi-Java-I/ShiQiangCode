package com.drstrong.health.cure.xxl.job;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.cure.dto.InvalidCureBacklogDTO;
import com.drstrong.health.cure.handler.PatientBacklogHandler;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/8/18 11:43
 * @ClassName: CureReserveJob
 * @Description : 复诊相关定时任务
 */
@Component
@Slf4j
public class CureReserveJob {

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    /**
     * 失效【复诊预约】患者待办
     */
    @XxlJob("invalidCureReservePatientBacklog")
    public ReturnT<String> invalidCureReservePatientBacklog(InvalidCureBacklogDTO dto) {
        XxlJobHelper.log("xxl-job, invalidCureReservePatientBacklog start.");
        log.info("start running invalidCureReservePatientBacklog task");
        patientBacklogHandler.invalidCureReservePatientBacklog(dto.getParam(), dto.getUcPatientIdList());
        log.info("end running invalidCureReservePatientBacklog task");
        XxlJobHelper.log("xxl-job, invalidCureReservePatientBacklog end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 失效【复诊提醒】患者待办
     */
    @XxlJob("invalidCureRemindPatientBacklog")
    public ReturnT<String> invalidCureRemindPatientBacklog(InvalidCureBacklogDTO dto) {
        XxlJobHelper.log("xxl-job, invalidCureRemindPatientBacklog start.");
        log.info("start running invalidCureRemindPatientBacklog task");
        patientBacklogHandler.invalidCureRemindPatientBacklog(dto.getParam(), dto.getUcPatientIdList());
        log.info("end running invalidCureRemindPatientBacklog task");
        XxlJobHelper.log("xxl-job, invalidCureRemindPatientBacklog end.");
        return ReturnT.SUCCESS;
    }

}
