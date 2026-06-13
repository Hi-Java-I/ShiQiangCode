package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientReservationFile;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPatientReservationFileDao;

/**
 * @author 王泽浩
 */
@Repository
public class PatientReservationFileDaoImpl extends DefaultBaseDaoImpl<PatientReservationFile, Long> implements IPatientReservationFileDao {

    /**
     * 通过预约ID获取预约详情
     * @param reservationId 预约ID
     * @return
     */
    @Override
    public List<PatientReservationFile> getByReservationId(Long reservationId) {
        String hql = "FROM PatientReservationFile PRF WHERE PRF.reservationId=?";
        return super.find(hql, reservationId);
    }
}
