package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.PatientPartyUser;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IPatientPartyUserDao extends IEntityDao<PatientPartyUser,Long> {

    PatientPartyUser findByUnionId(String partyUnionId);
}
