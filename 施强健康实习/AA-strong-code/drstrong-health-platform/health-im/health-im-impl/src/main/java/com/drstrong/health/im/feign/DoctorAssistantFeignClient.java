package com.drstrong.health.im.feign;

import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT)
@Component
public interface DoctorAssistantFeignClient {
    /**
     * 创建监管工单
     */
    @PostMapping(value = "/inner/doctor/register/send-to-assistant")
    Result sendWorkOrderToAssistant(@RequestBody CreateDoctorRegisterOrderRequest request);

    @PostMapping("/inner/doctor-assistant/doctor/bcaklog/list")
    @ApiOperation(value = "医生待办列表")
    Result<List<BacklogVO>> doctorBacklogList(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq);
}

