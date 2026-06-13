package com.naiterui.ehp.bs.doctor.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bs.doctor.interceptor.FeignInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @description DoctorAssistantFeginClient
 * @author huangpeng
 * @since 2025/12/3
 */
@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT, configuration = FeignInterceptor.class)
public interface DoctorAssistantFeginClient {

    @PostMapping(value = "/doctorList/addwhiteList")
    CommonResponse<Void> addwhiteList(@RequestParam("doctorId") Long doctorId, @RequestParam("doctorName") String doctorName, @RequestParam("type") Integer type);

}
