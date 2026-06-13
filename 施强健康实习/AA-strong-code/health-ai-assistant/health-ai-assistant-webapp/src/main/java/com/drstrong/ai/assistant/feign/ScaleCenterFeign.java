package com.drstrong.ai.assistant.feign;

import com.drstrong.ai.assistant.model.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author Zan
 * @Create 2025/11/22 11:38
 * @ClassName: ScaleCenterFeign
 * @Description : 量表中心Feign
 */
@FeignClient(name = "health-user", url = "${health-user.url:}")
public interface ScaleCenterFeign {

    @GetMapping("/inner/scale-center/queryLastScaleCenterResultByUcPatientIdAndUcDoctorId")
    Result queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                @RequestParam("ucPatientId") Long ucPatientId);
}
