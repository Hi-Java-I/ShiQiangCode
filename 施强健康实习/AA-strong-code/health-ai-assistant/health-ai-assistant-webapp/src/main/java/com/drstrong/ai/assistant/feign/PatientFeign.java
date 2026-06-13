package com.drstrong.ai.assistant.feign;

import com.drstrong.ai.assistant.model.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 患者feign
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:55 2025/7/9
 * @description ：患者feign
 */
@FeignClient(name = "health-patient", url = "${health-patient.url:}")
public interface PatientFeign {

    @GetMapping("/ai/patient/base-info")
    Result getPatientBaseInfo(@RequestParam(value = "ucDoctorId") Long ucDoctorId,
                              @RequestParam(value = "ucPatientId") Long ucPatientId);
}
