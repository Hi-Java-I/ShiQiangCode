package com.naiterui.ehp.bs.patient.plus;

import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.patient.feign.EmrFeginClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/7/7 10:22
 */
@Component
@Slf4j
public class EmrFeignClientPlus {
    @Resource
    private EmrFeginClient emrFeginClient;

    public PatientDiseaseDTO selectSupplementRecently(Long ucPatientId, Long ucDoctorId) {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            log.info("查询最新的病历数据：患者ID:{}, 医生ID：{}", ucPatientId, ucDoctorId);
            PatientDiseaseDTO patientDiseaseDTO = emrFeginClient.selectSupplementRecentlyResponseVO(ucPatientId, ucDoctorId);
            log.info("查询最新的病历数据结果：result：{}", patientDiseaseDTO);
            return patientDiseaseDTO;
        } catch (Exception e) {
            log.error("查询最新的病历数据失败", e);
        }
        return null;
    }
}
