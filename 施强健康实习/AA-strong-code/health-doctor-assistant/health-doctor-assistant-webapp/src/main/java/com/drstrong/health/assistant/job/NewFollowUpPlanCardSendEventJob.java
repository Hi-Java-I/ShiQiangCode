package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.model.dto.NewFollowupPlanCardSendLimitDTO;
import com.drstrong.health.assistant.model.dto.NewFollowupReminderTomorrowDTO;
import com.drstrong.health.assistant.service.IHelpPatientService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.utils.DateUtil;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Slf4j
public class NewFollowUpPlanCardSendEventJob {


    @Autowired
    IWorkOrderService workOrderService;

    @Autowired
    private IHelpPatientService helpPatientService;

    @XxlJob("startNewFollowupPlanCardJob")
    public ReturnT<String> startNewFollowupPlanCardJob(NewFollowupPlanCardSendLimitDTO dto) {
        if (Objects.isNull(dto)){
            return ReturnT.SUCCESS;
        }
        String param = dto.getParam();
        List<Long> ucDoctorIds = dto.getUcDoctorIds();
        log.info("疗效跟踪卡片定时任务发放-获取入参，判定是否定时任务param:{} ucDoctorIds:{}", param, ucDoctorIds);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        helpPatientService.sendNewFollowingCard(StringUtils.isBlank(param) ? LocalDateTime.now() : LocalDateTime.parse(param, formatter), ucDoctorIds);
        XxlJobHelper.log("xxl-job, startNewFollowupReminderTomorrowEventJob end.");
        return ReturnT.SUCCESS;
    }
}
