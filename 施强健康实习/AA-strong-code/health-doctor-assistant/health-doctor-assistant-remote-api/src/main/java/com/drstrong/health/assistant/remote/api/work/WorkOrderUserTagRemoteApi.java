package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.request.WorkOrderUserTagDTO;
import com.drstrong.health.assistant.model.response.WorkOrderUserTagVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author huangpeng
 * @description WorkOrderUserTagRemoteApi
 * @since 2024/11/22
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner")
public interface WorkOrderUserTagRemoteApi {

    @GetMapping("/workOrder/tag/getByUserId")
    Result<WorkOrderUserTagVO> getWorkOrderUserTagByUserId(@RequestParam("businessType") Integer businessType, @RequestParam("ucUserId") Long ucUserId);

    @PostMapping("/workOrder/tag/updateUserTag")
    Result<Void> updateUserTag(@RequestBody WorkOrderUserTagDTO workOrderUserTagDTO);
}
