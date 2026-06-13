package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.PatientDisease;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IPatientDiseaseDao extends IEntityDao<PatientDisease, Long> {

    PatientDisease getRemarkDisease(Long doctorId, Long patientId);

}
