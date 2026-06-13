package com.naiterui.ehp.bs.emr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.emr.entity.mysql.PatientLastDiagnosisEntity;

import java.util.List;

/**
 * 患者的最新诊断信息
 *
 * @author liuqiuyi
 * @date 2025/7/3 17:50
 */
public interface PatientLastDiagnosisService extends IService<PatientLastDiagnosisEntity> {

    /**
     * 写入诊断
     *
     * @param doctorId
     * @param patientId
     * @param diagnosisList
     * @author liuqiuyi
     * @date 2025/7/3 17:58
     */
    void putDiagnosis(Long doctorId, Long patientId, List<String> diagnosisList);
}
