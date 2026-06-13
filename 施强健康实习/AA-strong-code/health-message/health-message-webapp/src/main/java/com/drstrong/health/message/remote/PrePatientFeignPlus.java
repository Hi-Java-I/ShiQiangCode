package com.drstrong.health.message.remote;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.patient.PrePatientResponse;
import com.drstrong.health.message.fegin.IPatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class PrePatientFeignPlus {

    @Resource
    private IPatientFeignClient patientFeignClient;

    public PrePatientResponse getPrePatientById(Long id) {
        try {
            Result<PrePatientResponse> result = patientFeignClient.getPrePatientById(id);
            log.info("患者预存档案服务调用getPrePatientById,参数id：{},result:{}", id, result);
            return result.getData();
        }catch (Exception e) {
            log.error("患者预存档案服务调用getPrePatientById,参数id:{}", id, e);
            return null;
        }
    }

    public PrePatientResponse getPrePatientByPhone(String phone) {
        try {
            Result<PrePatientResponse> result = patientFeignClient.getPrePatientByPhone(phone);
            log.info("患者预存档案服务调用getPrePatientByPhone,参数phone：{},result:{}", phone, result);
            return result.getData();
        }catch (Exception e) {
            log.error("患者预存档案服务调用getPrePatientByPhone,参数phone:{}", phone, e);
            return null;
        }
    }
}
