package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.dto.FollowupTaskEventJobDTO;
import com.drstrong.health.assistant.service.IWorkOrderTaskService;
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

@Slf4j
public class FollowupTrackCreateEventJob {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startFollowupTrackCreateEventJob")
    public ReturnT<String> startFollowupTrackCreateEventJob(FollowupTaskEventJobDTO dto) {
        XxlJobHelper.log("xxl-job, startFollowupTrackCreateEventJob start.");
        startFollowupTrackCreateEventHandler(dto.getParam(), dto.getUcDoctorIds());
        XxlJobHelper.log("xxl-job, startFollowupTrackCreateEventJob end.");
        return ReturnT.SUCCESS;
    }

    private void startFollowupTrackCreateEventHandler(String param, List<Long> ucDoctorIds) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDate date = StringUtils.isBlank(param)
                    ? LocalDate.now().minusDays(1)
                    : LocalDateTime.parse(param, formatter).toLocalDate();
            workOrderTaskService.followupTrackCreateEvent(date, ucDoctorIds);
        } catch (Exception e) {
            XxlJobHelper.handleFail("复诊跟踪定时任务异常，请查看日志并处理");
            log.error("startFollowupTrackCreateEventHandler fail", e);
        }
    }

}
