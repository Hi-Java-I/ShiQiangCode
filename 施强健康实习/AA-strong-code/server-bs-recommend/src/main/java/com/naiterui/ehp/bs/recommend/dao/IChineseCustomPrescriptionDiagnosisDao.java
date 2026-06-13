package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomPrescriptionDiagnosis;

/**
 * 中医常用处方诊断
 */
public interface IChineseCustomPrescriptionDiagnosisDao extends IEntityDao<ChineseCustomPrescriptionDiagnosis, Long> {

    void delByPrescriptionId(Long prescriptionId);

    void delByPrescriptionIdReal(Long prescriptionId);

}
