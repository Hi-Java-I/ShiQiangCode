package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrVisitRecord;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPatientVisitRecordDao;

@Repository
public class PatientVisitRecordDaoImpl extends DefaultBaseDaoImpl<DrVisitRecord,Long> implements IPatientVisitRecordDao {

    @Override
    public DrVisitRecord getVisitDetailsById(Long visitId) {
        return super.get(visitId);
    }

    @Override
    public DrVisitRecord getVisitDetailsByIdLock(Long visitId) {
        List<DrVisitRecord> list = super.findByLock(" from DrVisitRecord where id = ? ", new Object[] { visitId });
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public void updateVisitRecord(DrVisitRecord visitRecord) {
        super.update(visitRecord);
    }

}
