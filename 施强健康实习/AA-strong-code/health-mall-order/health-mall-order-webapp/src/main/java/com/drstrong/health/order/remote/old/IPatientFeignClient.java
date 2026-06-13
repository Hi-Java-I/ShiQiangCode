package com.drstrong.health.order.remote.old;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.old.OldResponseVO;
import com.naiterui.ehp.bp.bo.patient.PatientBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "health-patient")
public interface IPatientFeignClient {

    int PATIENT_PUSH_PLATFORMID = 2;
    int ORDER_DELIVERY = 10;
    int ORDER_NO_BUY = 11;
    int ORDER_WAIT_DELIVERY = 33;


    @Async
    @RequestMapping("inner/push")
    OldResponseVO<Boolean> patientPush(@RequestParam("platformId") Integer platformId,
                                       @RequestParam("templateId") Integer templateId,
                                       @RequestParam("paramData") String paramDate);

    @RequestMapping("inner/patient/base")
    PatientBO getBaseInfo(@RequestParam("patientId") Long patientId) throws BusinessException;


    /**
     * 获取患者头像
     *
     * @param ucPatientId
     * @return {@link String}
     */
    @GetMapping("inner/patient/headUrl")
    ResponseVO<String> getHeadUrl(@RequestParam("patientId") Long ucPatientId);
}
