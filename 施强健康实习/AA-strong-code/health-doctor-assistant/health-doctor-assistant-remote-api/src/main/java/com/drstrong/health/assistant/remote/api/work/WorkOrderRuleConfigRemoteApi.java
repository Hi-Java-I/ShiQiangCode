package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.response.WorkOrderRuleConfigVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author huangpeng
 * @description WorkOrderRuleConfigRemoteApi
 * @since 2024/11/21
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner")
public interface WorkOrderRuleConfigRemoteApi {

    @GetMapping("/workOrder/rule/getRuleListByBusinessType")
    Result<List<WorkOrderRuleConfigVO>> getRuleListByBusinessType(@RequestParam("businessType") Integer businessType);
}
