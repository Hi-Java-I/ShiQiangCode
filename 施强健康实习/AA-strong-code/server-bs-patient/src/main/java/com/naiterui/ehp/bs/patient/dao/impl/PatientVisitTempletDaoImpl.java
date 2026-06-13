package com.naiterui.ehp.bs.patient.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrVisitTemplet;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPatientVisitTempletDao;

@Repository
public class PatientVisitTempletDaoImpl extends DefaultBaseDaoImpl<DrVisitTemplet,Long> implements IPatientVisitTempletDao {

    @Override
    public DrVisitTemplet getTempletById(Long templetId) {
        return super.get(templetId);
    }

}
