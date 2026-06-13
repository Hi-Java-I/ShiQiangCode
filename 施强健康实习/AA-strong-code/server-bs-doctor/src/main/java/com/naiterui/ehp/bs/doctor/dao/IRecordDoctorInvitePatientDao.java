package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.RecordDoctorInvitePatientPo;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IRecordDoctorInvitePatientDao extends IEntityDao<RecordDoctorInvitePatientPo, Long> {

    RecordDoctorInvitePatientPo getRecordDoctorInvitePatientPo(Long doctorId);
}
