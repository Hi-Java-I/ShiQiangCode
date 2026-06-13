package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrPatientRemarknameDao;

@Repository
public class DrPatientRemarknameDaoImpl extends DefaultBaseDaoImpl<DrPatientRemarkname,Long> implements IDrPatientRemarknameDao {

    @Override
    public List<DrPatientRemarkname> findPatientRemarkName(Long doctorId, Long patientId) {
        String hql = " from DrPatientRemarkname where doctorId=? and patientId=? ";
        return super.find(hql, doctorId, patientId);
    }

}
