package com.drstrong.health.order.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.patient.PatientBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceNameConstants.PATIENT, configuration = FeignConfiguration.class)
public interface IPatientFeignClient {

    @RequestMapping("inner/patient/base")
    PatientBO getBaseInfo(@RequestParam("patientId") Long patientId) throws BusinessException;
}
