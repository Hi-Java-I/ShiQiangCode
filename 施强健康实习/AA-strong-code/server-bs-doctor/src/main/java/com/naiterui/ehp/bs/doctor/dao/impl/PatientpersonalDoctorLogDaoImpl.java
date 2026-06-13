package com.naiterui.ehp.bs.doctor.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.domain.PatientpersonalDoctorLog;
import com.naiterui.ehp.bs.doctor.dao.IPatientpersonalDoctorLogDao;

/**
 * @author wangzehao
 * @date 2018/9/20 11:30 AM
 * @since 1.0.0
 */
@Repository
public class PatientpersonalDoctorLogDaoImpl extends DefaultBaseDaoImpl<PatientpersonalDoctorLog, Long> implements IPatientpersonalDoctorLogDao {
}
