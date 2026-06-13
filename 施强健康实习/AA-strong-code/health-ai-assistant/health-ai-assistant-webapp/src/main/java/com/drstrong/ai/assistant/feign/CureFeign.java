package com.drstrong.ai.assistant.feign;

import com.drstrong.ai.assistant.model.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author: zsy
 * @Date: 2025/10/16 14:19
 */
@FeignClient(name = "health-cure", url = "${health-cure.url:}")
public interface CureFeign {

    /**
     * 查询患者最近一次就诊信息
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/cure/inner/selectCureRecently")
    Result selectCureRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

}
