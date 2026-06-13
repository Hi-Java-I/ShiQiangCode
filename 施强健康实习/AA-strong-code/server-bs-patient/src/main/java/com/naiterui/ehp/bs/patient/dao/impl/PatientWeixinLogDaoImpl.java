package com.naiterui.ehp.bs.patient.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPatientWeixinLogDao;
import com.naiterui.ehp.bs.patient.domain.PatientWeixinLog;

@Repository
public class PatientWeixinLogDaoImpl extends DefaultBaseDaoImpl<PatientWeixinLog, Long> implements IPatientWeixinLogDao {
}
