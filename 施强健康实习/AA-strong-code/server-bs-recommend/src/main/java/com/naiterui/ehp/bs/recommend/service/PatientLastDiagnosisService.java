package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.bean.entity.PatientLastDiagnosisEntity;

import java.util.List;

/**
 * 患者的最新诊断信息
 *
 * @author liuqiuyi
 * @date 2025/7/3 17:50
 */
public interface PatientLastDiagnosisService extends IService<PatientLastDiagnosisEntity> {

    /**
     * 写入诊断+锁
     *
     * @author liuqiuyi
     * @date 2025/8/28 11:11
     */
    void putDiagnosisAsLock(Long doctorId, Long patientId, List<String> diagnosisList);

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
