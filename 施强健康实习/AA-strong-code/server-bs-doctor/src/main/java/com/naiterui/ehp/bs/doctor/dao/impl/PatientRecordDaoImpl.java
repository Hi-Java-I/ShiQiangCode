/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientRecord;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IPatientRecordDao;

/**
 * @Description 患者病历持久层

 * @version 2015年6月22日 下午1:39:23 by chenlin
 */
@Repository
public class PatientRecordDaoImpl extends DefaultBaseDaoImpl<PatientRecord, Long> implements IPatientRecordDao {


    @Override
    public Page<PatientRecord> findPageRecordsByType(Long doctorId, Long patientId, Integer type, int page, int num) {
        String hql = "from PatientRecord where doctorId = ? and patientId = ? and type = ? order by createdAt desc";
        Page<PatientRecord> result = this.pagedQuery(hql, page, num, doctorId, patientId, type);
        return result;
    }

    @Override
    public List<PatientRecord> findContactRecords(Long contactId, Long doctorId) {
        String hql = "from PatientRecord where patientId = ? and doctorId = ? and type=?";
        List<PatientRecord> records = this.find(hql, contactId, doctorId, PatientRecord.RECORD_TYPE_CONTACTS);
        return records;
    }

    @Override
    public PatientRecord findPatientRecordByUuid(String uuid) {
        String hql = "FROM PatientRecord WHERE uuid = ?";
        List<PatientRecord> list = super.find(hql, uuid);
        if (list == null) {
            return null;
        } else {
            return list.isEmpty() ? null : list.get(0);
        }
    }

}
