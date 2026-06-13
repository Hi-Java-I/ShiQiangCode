package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.PatientLastDiagnosisEntity;

import java.util.List;
import java.util.Map;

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

    /**
     * 根据医生Id和患者Id查询诊断信息
     *
     * @author liuqiuyi
     * @date 2025/7/3 19:23
     */
    List<PatientLastDiagnosisEntity> queryDiagnosisByDoctorIdAndPatientIds(Long doctorId, List<Long> patientIds);

    /**
     * 根据医生Id和患者Id查询诊断信息,转成map
     *
     * @author liuqiuyi
     * @date 2025/7/3 19:23
     */
    Map<Long, PatientLastDiagnosisEntity> queryDiagnosisByDoctorIdAndPatientIdsToMap(Long doctorId, List<Long> patientIds);

    /**
     * 根据医生Id和患者Id查询诊断信息,只返回诊断信息,转成map
     *
     * @author liuqiuyi
     * @date 2025/7/3 19:23
     */
    Map<Long, List<String>> queryByDoctorIdAndPatientIdsToDiagnosisMap(Long doctorId, List<Long> patientIds);

    /**
     * 数据修复接口，从redis中获取内容，存储到数据库中
     *
     * @author liuqiuyi
     * @date 2025/7/3 19:49
     */
    @Deprecated
    void diagnosisRedisInfoToSaveDb(Long doctorId, Integer setExpire);
}
