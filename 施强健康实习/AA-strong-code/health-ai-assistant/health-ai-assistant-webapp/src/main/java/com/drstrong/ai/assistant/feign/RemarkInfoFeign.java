package com.drstrong.ai.assistant.feign;

import com.drstrong.ai.assistant.model.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 备注feign
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:34 2025/8/14
 * @description ：备注feign
 */
@FeignClient(name = "health-user", url = "${health-user.url:}")
public interface RemarkInfoFeign {

    @GetMapping("/user/remark/getPatientTogetherRemark")
    Result getPatientTogetherRemark(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);
}
