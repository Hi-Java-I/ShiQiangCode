package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientRecord;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPatientRecordDao;

@Repository
public class PatientRecordDaoImpl extends DefaultBaseDaoImpl<PatientRecord,Long> implements IPatientRecordDao {

    @Override
    public void saveOrUpdate(PatientRecord record) {
        super.saveOrUpdate(record);
    }

    @Override
    public List<PatientRecord> getContactRecords(List<Long> contactIds) {
        List<PatientRecord> records = new ArrayList<>();
        if (contactIds == null || contactIds.size() == 0) {
            return records;
        }
        String hql = "from PatientRecord where type = " + PatientRecord.RECORD_TYPE_CONTACTS + " and patientId in ("
                + contactIds.toString().replace("[", "").replace("]", "") + ")";
        records = find(hql);
        return records;
    }

}
