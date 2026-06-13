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
public class RequireFollowCancelByCureReserveEventJob {


    @Autowired
    IWorkOrderService workOrderService;

    @Autowired
    private IRequireFollowWorkService requireFollowWorkService;

    @XxlJob("cancelRequireFollowByCureReserve")
    public ReturnT<String> cancelRequireFollowByCureReserve(RequireFollowEventJobLimitDTO dto) {
        String param = dto.getParam();
        List<Long> ucPatientIds = dto.getUcPatientIds();
        log.info("预约单生成，取消推送需求跟踪数据定时任务获取入参，判定是否定时任务param:{} ucPatientIds:{}", param, ucPatientIds);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        requireFollowWorkService.cancelRequireFollowByCureReserve(StringUtils.isBlank(param) ? LocalDateTime.now().plusDays(-1) : LocalDateTime.parse(param, formatter), ucPatientIds);
        XxlJobHelper.log("xxl-job, cancelRequireFollowByCureReserve end.");
        return ReturnT.SUCCESS;
    }
}
