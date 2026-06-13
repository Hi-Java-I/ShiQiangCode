package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.model.request.PrescriptionDeniedEventRequest;
import com.drstrong.health.assistant.model.request.ToAddFollowupDateCreateEventRequest;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @ClassName WorkSendEventRemoteApi
 * @Description
 * @Author xuchenkang
 * @Date 2024/4/26 11:28
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT)
public interface WorkSendEventRemoteApi {

    @PostMapping("/workOrder/helpBdWorkOrder")
    Result<String> helpBdWorkOrder(@RequestBody GenerateOrderRequest request);

    @PostMapping("/workOrder/sendToAddFollowupDateCreateEvent")
    Result<Boolean> sendToAddFollowupDateCreateEvent(@RequestBody ToAddFollowupDateCreateEventRequest request);

    @PostMapping("/workOrder/prescriptionRecomDenied")
    Result<String> prescriptionRecomDenied(@RequestBody PrescriptionDeniedEventRequest request);

}
