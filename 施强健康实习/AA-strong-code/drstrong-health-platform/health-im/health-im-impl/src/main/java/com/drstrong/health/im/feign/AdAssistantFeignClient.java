package com.drstrong.health.im.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.im.domain.vo.AssistantDoctorResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Component
@FeignClient(name = ServiceNameConstants.ASSISTANT, path = "/inner/assistant")
public interface AdAssistantFeignClient {

    /**
     * 根据医生ucId 获取绑定的BDId
     *
     * @author liuqiuyi
     * @date 2025/9/28 13:45
     */
    @GetMapping("/findBusinessByUcDoctorId")
    Result<AssistantDoctorResponse> findBusinessByUcDoctorId(@RequestParam(value = "ucDoctorId") Long ucDoctorId);
}
