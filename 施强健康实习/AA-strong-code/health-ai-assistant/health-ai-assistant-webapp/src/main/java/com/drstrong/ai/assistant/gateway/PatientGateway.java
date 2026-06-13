package com.drstrong.ai.assistant.gateway;

import com.alibaba.fastjson.JSON;
import com.drstrong.ai.assistant.feign.PatientFeign;
import com.drstrong.ai.assistant.model.common.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 患者信息gateway
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 19:35 2025/7/3
 * @description ：患者信息gateway
 */
@Component
@Slf4j
public class PatientGateway {

    @Resource
    private PatientFeign patientFeign;

    public Object getPatientBaseInfo(Long ucDoctorId, Long ucPatientId) {
        try {
            Result patientBaseInfo = patientFeign.getPatientBaseInfo(ucDoctorId, ucPatientId);
//            if (Objects.isNull(patientBaseInfo) || !patientBaseInfo.getSuccess()) {
//                log.error("获取患者信息失败，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, patientBaseInfo);
////                throw new RuntimeException("获取患者信息失败");
//                return null;
//            }
            log.info("获取患者信息成功，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, patientBaseInfo);
            return patientBaseInfo.getData();
        }catch (Exception e) {
            log.error("获取患者信息失败，ucDoctorId:{},ucPatientId:{},error:{}", ucDoctorId, ucPatientId, e);
            throw new RuntimeException("获取患者信息失败");
        }

    }
}
