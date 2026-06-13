package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.model.dto.HospitalFollowupWorkOrderCreateDTO;
import com.drstrong.health.assistant.model.dto.NewFollowupPlanCardSendLimitDTO;
import com.drstrong.health.assistant.service.IHelpPatientService;
import com.drstrong.health.assistant.service.IHospitalFollowupService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Slf4j
public class HospitalFollowupWorkOrderEventJob {


    @Autowired
    IWorkOrderService workOrderService;

    @Autowired
    private IHospitalFollowupService hospitalFollowupService;

    public ReturnT<String> createHospitalFollowupWorkOrderJob(HospitalFollowupWorkOrderCreateDTO dto) {
        if (Objects.isNull(dto)){
            return ReturnT.SUCCESS;
        }
        String param = dto.getParam();
        List<Long> ucPatientIds = dto.getUcPatientIds();
        log.info("合作医院获取每日随访任务工单-获取入参，判定是否定时任务param:{} ucPatientIds:{}", param, ucPatientIds);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        hospitalFollowupService.createHospitalFollowupWorkOrderJob(StringUtils.isBlank(param) ? LocalDateTime.now() : LocalDateTime.parse(param, formatter), ucPatientIds);
        XxlJobHelper.log("xxl-job, createHospitalFollowupWorkOrderJob end.");
        return ReturnT.SUCCESS;
    }
}
