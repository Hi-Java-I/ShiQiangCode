package com.drstrong.health.eventcenter.feign.followupEngine;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.FuFollowupSendMqMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@FeignClient(name = ServiceNameConstants.FOLLOWUP_ENGINE, url = "${feign.url.followupEngine}")
public interface FollowupEngineFeignClient {

    @PostMapping(value = "/inner/mq/fuFollowupPlan/send")
    void followupPlanSend(@RequestBody FuFollowupSendMqMsg message);

}
