package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrSpecPatient;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrSpecPatientDao;

/**
 * 医生特别关注患者持久层实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrSpecPatientDaoImpl extends DefaultBaseDaoImpl<DrSpecPatient, Long> implements IDrSpecPatientDao {

    @Override
    public void saveOrUpdate(DrSpecPatient specPatient) {
        super.saveOrUpdate(specPatient);
    }

    @Override
    public List<Long> getSpecPatientIdsByDoctorId(Long doctorId) {
        String hql = "from DrSpecPatient where doctorId = ?";
        List<DrSpecPatient> result = this.find(hql, doctorId);
        return result.stream().map(DrSpecPatient::getPatientId).collect(Collectors.toList());
    }

    @Override
    public DrSpecPatient getSpecPatient(Long doctorId, Long patientId) {
        String hql = "from DrSpecPatient where doctorId = ? and patientId = ?";
        return this.findOne(hql, doctorId, patientId);
    }

    @Override
    public void deleteSpecPatient(DrSpecPatient specPatient) {
        super.remove(specPatient);
    }

}
