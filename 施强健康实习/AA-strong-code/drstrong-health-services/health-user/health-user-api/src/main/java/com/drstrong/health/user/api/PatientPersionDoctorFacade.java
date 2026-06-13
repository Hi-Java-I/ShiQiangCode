package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.vo.patientpersiondoctor.PatientPersonDoctorVO;
import io.swagger.annotations.Api;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author: wuheng
 * @decription:
 * @date: 2025/8/14 17:00
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/patientPersonDoctor")
@Api(tags = "患者绑定医生API")
public interface PatientPersionDoctorFacade {

    @GetMapping("/queryPatientPersonDoctorList")
    Result<List<PatientPersonDoctorVO>> queryPatientPersonAuthList(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId);
}
