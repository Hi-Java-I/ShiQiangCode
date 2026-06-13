package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.model.dto.NewFollowupPlanCardSendLimitDTO;
import com.drstrong.health.assistant.model.dto.RequireFollowEventJobLimitDTO;
import com.drstrong.health.assistant.service.IHelpPatientService;
import com.drstrong.health.assistant.service.IRequireFollowWorkService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class RequireFollowCreateGeneratedEventJob {


    @Autowired
    IWorkOrderService workOrderService;

    @Autowired
    private IRequireFollowWorkService requireFollowWorkService;

    @XxlJob("createGeneratedRequireFollow")
    public ReturnT<String> createGeneratedRequireFollow(RequireFollowEventJobLimitDTO dto) {
        String param = dto.getParam();
        List<Long> ucPatientIds = dto.getUcPatientIds();
        log.info("实际生成需求跟踪后续操作定时任务发放-获取入参，判定是否定时任务param:{} ucPatientIds:{}", param, ucPatientIds);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        requireFollowWorkService.createGeneratedRequireFollow(StringUtils.isBlank(param) ? LocalDateTime.now() : LocalDateTime.parse(param, formatter), ucPatientIds);
        XxlJobHelper.log("xxl-job, createGeneratedRequireFollow end.");
        return ReturnT.SUCCESS;
    }
}
