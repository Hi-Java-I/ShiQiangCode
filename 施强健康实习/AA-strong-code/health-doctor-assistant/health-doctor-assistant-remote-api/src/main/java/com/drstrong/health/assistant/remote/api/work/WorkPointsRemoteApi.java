package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.request.schedule.AddPointsByRecommendRequest;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant/workPoints")
public interface WorkPointsRemoteApi {

    @PostMapping("/addPointsByOfflineRecommend")
    CommonResponse<Void> addPointsByOfflineRecommend(@RequestBody AddPointsByRecommendRequest request);

}
