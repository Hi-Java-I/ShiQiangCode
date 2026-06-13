package com.naiterui.ehp.bs.recommend.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.DrCommonPrescriptionDiagnosis;
import com.naiterui.ehp.bs.recommend.dao.IDrCommonPrescriptionDiagnosisDao;
import org.springframework.stereotype.Repository;


/**
 * 西药常用处方诊断
 */
@Repository
public class DrCommonPrescriptionDiagnosisDaoImpl extends DefaultBaseDaoImpl<DrCommonPrescriptionDiagnosis, Long> implements IDrCommonPrescriptionDiagnosisDao {
}
