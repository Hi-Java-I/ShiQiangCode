package com.naiterui.ehp.bs.cms.modules.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

//@FeignClient(name = "health-emr", url = "${ehp.domain.emr}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.EMR, configuration = BusinessFeignClientsConfiguration.class)
public interface EmrFeignClient {

    @PostMapping("patient/case/list")
    Object patientCaseList(@RequestParam("patientId") Long patientId, @RequestParam("page") int page,
                           @RequestParam("num") int num) throws BusinessException;

    //获取病历信息
    @PostMapping("record/latelyMedicalRecord")
    Object getMedicalRecord(@RequestParam("doctorId")Long doctorId, @RequestParam("patientId")Long patientId);


}
