package com.drstrong.health.message.remote.api.systemAlarm;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "health-message", path = "/systemAlarm")
public interface SystemAlarmApi {

    @PostMapping("/construction/alarm/push")
    Result<Boolean> sendPushSystemAlarm(@RequestBody ConstructionAlarmRequest constructionAlarmRequest);


    @PostMapping("/phoneCallsHandling/push")
    Result<Boolean> sendPushPhoneCallsHandling();

}
