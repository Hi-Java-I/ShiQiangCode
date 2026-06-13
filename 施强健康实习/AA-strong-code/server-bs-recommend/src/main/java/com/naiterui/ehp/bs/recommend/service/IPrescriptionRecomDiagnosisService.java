package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomDiagnosisEntity;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
* 处方推荐诊断表
*
* @author zzw
* @date 2021-11-01 10:09:26
*/

public interface IPrescriptionRecomDiagnosisService extends IService<PrescriptionRecomDiagnosisEntity> {

    List<Long> getRecomIdByDiagnosisIds(List<Long> diagnosisIds, Integer agencyId);

    boolean removeByPrescriptionRecomId(Long prescriptionRecomId);

    void logicRemoveByPrescriptionRecomId(Long prescriptionRecomId, Date now, Long ucDoctorId);

    List<PrescriptionRecomDiagnosisEntity> getByPrescriptionRecomId(Long prescriptionRecomId);

    List<PrescriptionRecomDiagnosisEntity> getByPrescriptionRecomIds(Collection<Long> prescriptionRecomIds);
}