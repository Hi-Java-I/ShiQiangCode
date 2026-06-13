package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DoctorRelation;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IDoctorRelationDao extends IEntityDao<DoctorRelation, Long> {

    DoctorRelation getLogByDoctorId(Long doctorId);

}