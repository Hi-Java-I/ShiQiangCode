package com.drstrong.ai.assistant.feign;

import com.drstrong.ai.assistant.model.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author: xck
 * @Date: 2025/10/30 14:19
 */
@FeignClient(name = "health-user", url = "${health-user.url:}")
public interface UserFeign {

    /**
     * 查询医患绑定关系
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/user/selectDoctorPatientBinding")
    Result selectDoctorPatientBinding(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

}
