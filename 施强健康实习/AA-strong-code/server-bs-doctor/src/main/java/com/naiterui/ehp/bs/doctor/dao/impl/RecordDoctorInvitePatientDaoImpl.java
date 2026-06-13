package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.RecordDoctorInvitePatientPo;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IRecordDoctorInvitePatientDao;

@Repository
public class RecordDoctorInvitePatientDaoImpl extends
        DefaultBaseDaoImpl<RecordDoctorInvitePatientPo, Long> implements IRecordDoctorInvitePatientDao {

    @Override
    public RecordDoctorInvitePatientPo getRecordDoctorInvitePatientPo(Long doctorId) {
        List<RecordDoctorInvitePatientPo> list = super
                .find("from RecordDoctorInvitePatientPo where doctorId=?", doctorId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
}
