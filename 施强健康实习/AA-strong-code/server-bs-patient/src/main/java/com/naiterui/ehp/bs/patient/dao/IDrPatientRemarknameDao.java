package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IDrPatientRemarknameDao extends IEntityDao<DrPatientRemarkname,Long> {

    List<DrPatientRemarkname> findPatientRemarkName(Long doctorId, Long patientId);
}
