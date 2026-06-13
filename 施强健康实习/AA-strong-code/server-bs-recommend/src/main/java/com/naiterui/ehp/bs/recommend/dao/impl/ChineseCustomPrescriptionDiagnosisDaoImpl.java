package com.naiterui.ehp.bs.recommend.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomPrescriptionDiagnosis;
import com.naiterui.ehp.bs.recommend.dao.IChineseCustomPrescriptionDiagnosisDao;
import org.springframework.stereotype.Repository;

@Repository
public class ChineseCustomPrescriptionDiagnosisDaoImpl extends DefaultBaseDaoImpl<ChineseCustomPrescriptionDiagnosis, Long> implements IChineseCustomPrescriptionDiagnosisDao {
    @Override
    public void delByPrescriptionId(Long prescriptionId) {
        String sql = "UPDATE chinese_custom_prescription_diagnosis SET invalid = 1 WHERE prescription_id = ?";
        super.executeSQL(sql, prescriptionId);
    }

    @Override
    public void delByPrescriptionIdReal(Long prescriptionId) {
        String sql = "delete from chinese_custom_prescription_diagnosis WHERE prescription_id = ?";
        super.executeSQL(sql, prescriptionId);
    }

}
