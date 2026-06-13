package com.drstrong.health.eventcenter.feign.eventactionprocessor;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.model.request.trigger.TriggerParamRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/2/13 19:53
 */
@FeignClient(name = "health-event-action-processor", path="/inner/event-action", contextId = "health-event-action-processor", url = "${health-event-action-processor.url:}")
public interface EventActionTriggerRemoteApi {
    @PostMapping("/trigger")
    Result<Void> trigger(@RequestBody TriggerParamRequest triggerParamRequest);
}
