package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.PatientReservationFile;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IPatientReservationFileDao extends IEntityDao<PatientReservationFile, Long> {

    /**
     * 通过预约ID获取预约详情
     * @param reservationId 预约ID
     * @return
     */
    List<PatientReservationFile> getByReservationId(Long reservationId);

}
