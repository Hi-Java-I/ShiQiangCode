package com.drstrong.health.assistant.remote.api.hospital.follow;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.doctorassistant.PatientAddRelationDTO;
import com.drstrong.health.common.mq.workOrder.business.HospitalFollowupCreateMqMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @ClassName FollowupWorkOrderRemoteApi
 * @Description
 * @Author xuchenkang
 * @Date 2025/7/1 16:19
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant/followup/work/order")
public interface FollowupWorkOrderRemoteApi {
    /**
     * 创建随访任务工单
     */
    @PostMapping("/createFollowupWorkOrder")
    Result<String> createFollowupWorkOrder(@RequestBody HospitalFollowupCreateMqMsg mqMsg);
}
