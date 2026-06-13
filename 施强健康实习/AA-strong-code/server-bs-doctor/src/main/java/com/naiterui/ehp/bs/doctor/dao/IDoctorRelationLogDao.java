package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DoctorRelationLog;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

public interface IDoctorRelationLogDao extends IEntityDao<DoctorRelationLog, Long> {

    Page<DoctorRelationLog> getLogByPage(Long doctorId, int page, int num);

    DoctorRelationLog getRecentByDoctorId(Long doctorId);

}