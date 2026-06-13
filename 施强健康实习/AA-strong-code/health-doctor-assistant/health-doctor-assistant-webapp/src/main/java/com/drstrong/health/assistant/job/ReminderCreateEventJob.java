package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.model.dto.NewFollowupReminderTomorrowDTO;
import com.drstrong.health.assistant.service.IAdScheduleThemeService;
import com.drstrong.health.assistant.service.IHelpPatientService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.utils.DateUtil;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * /**
 *
 * @author Administrator
 * @title PrivateRecordJob
 * @date 2022/7/29/029 15:15
 * @description TODO
 */
@Slf4j
public class ReminderCreateEventJob {

    @Autowired
    private IAdScheduleThemeService scheduleThemeService;

    @Resource
    private IHelpPatientService helpPatientService;

    @Autowired
    private IWorkOrderService workOrderService;


    @XxlJob("startReminderCreateEventJob")
    public ReturnT<String> startReminderCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, startReminderCreateEventJob start.");
        startReminderCreateEventHandler();
        XxlJobHelper.log("xxl-job, startReminderCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startReminderCreateEventHandler() {
        try {
            //复诊预约优化 删除
            //scheduleThemeService.createReminderWorkOrder();
        } catch (Exception e) {
            log.error("startReminderCreateEventHandler fail", e);
        }
    }

    @XxlJob("startAmFollowUpReminderEventJob")
    public ReturnT<String> startAmFollowUpReminderEventJob(String param) {
        XxlJobHelper.log("xxl-job, startAmFollowUpReminderEventJob start.");
        startFollowUpReminderEventHandler(LocalDate.now(), 1);
        XxlJobHelper.log("xxl-job, startAmFollowUpReminderEventJob end.");
        return ReturnT.SUCCESS;
    }

    @XxlJob("startPmFollowUpReminderEventJob")
    public ReturnT<String> startPmFollowUpReminderEventJob(String param) {
        XxlJobHelper.log("xxl-job, startPmFollowUpReminderEventJob start.");
        startFollowUpReminderEventHandler(LocalDate.now().plusDays(1), 2);
        XxlJobHelper.log("xxl-job, startPmFollowUpReminderEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startFollowUpReminderEventHandler(LocalDate localDate, Integer reminderType) {
        try {
            helpPatientService.followUpReminderSendGzhMsg(localDate, reminderType);
        } catch (Exception e) {
            log.error("startFollowUpReminderEventHandler fail", e);
        }
    }

    @XxlJob("startNewFollowupReminderTomorrowEventJob")
    public ReturnT<String> startAiFollowupReminderTomorrowEventJob(NewFollowupReminderTomorrowDTO dto) {
        String param = dto.getParam();
        List<Long> ucDoctorIds = dto.getUcDoctorIds();
        log.info("获取入参，判定是否定时任务param:{} ucDoctorIds:{}", param, ucDoctorIds);
        XxlJobHelper.log("xxl-job, startNewFollowupReminderTomorrowEventJob start.：{} ucDoctorIds:{}", param, ucDoctorIds);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT);
        workOrderService.startAiFollowupReminderTomorrowEventJob(StringUtils.isBlank(param) ? LocalDate.now() : LocalDate.parse(param, dtf), ucDoctorIds);
        XxlJobHelper.log("xxl-job, startNewFollowupReminderTomorrowEventJob end.");
        return ReturnT.SUCCESS;
    }
}
