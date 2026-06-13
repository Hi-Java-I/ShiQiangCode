package com.drstrong.health.eventcenter.feign.followup;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.ActivityCyclePlanTaskMqMsg;
import com.drstrong.health.common.mq.CreatePlanMqMsg;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@FeignClient(name = ServiceNameConstants.FOLLOWUP, url = "${feign.url.followup}")
public interface FollowupFeignClient {

    @PostMapping(value = "/inner/mq/followup/followUpCreate")
    void followUpCreate(@RequestBody CreatePlanMqMsg message);

    @PostMapping(value = "/inner/mq/followup/followUpWorkOrder")
    void followUpWorkOrder(@RequestBody DoctorAssistantMqMsg message);

    @PostMapping(value = "/inner/mq/followup/efficacyTrackingWorkOrder")
    void efficacyTrackingWorkOrder(@RequestBody FollowupPlanToBeConfirmedMqMsg message);

    @PostMapping(value = "/inner/mq/followup/addReminderScheduleTheme")
    void addReminderScheduleTheme(@RequestBody DoctorAssistantMqMsg message);

    @PostMapping(value = "/inner/mq/followup/followup/task")
    void followUpTask(@RequestBody ActivityCyclePlanTaskMqMsg activityCyclePlanTaskMqMsg);

    @PostMapping(value = "/inner/mq/followup/followup/execute")
    void followUpExecute(@RequestBody ActivityCyclePlanTaskMqMsg activityCyclePlanTaskMqMsg);
}
