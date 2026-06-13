package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Component;

import com.naiterui.ehp.bp.domain.PatientPartyUser;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPatientPartyUserDao;

@Component
public class PatientPartyUserDaoImpl extends DefaultBaseDaoImpl<PatientPartyUser,Long> implements IPatientPartyUserDao {

    @Override
    public PatientPartyUser findByUnionId(String partyUnionId) {
        String sql = "from PatientPartyUser p where p.partyUnionId = ?";
        List<PatientPartyUser> patients;
        patients = super.find(sql, partyUnionId);
        return patients.size() > 0 ? patients.get(0) : null;
    }

}