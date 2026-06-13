package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DoctorRelationLog;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IDoctorRelationLogDao;

@Repository
public class DoctorRelationLogDaoImpl extends DefaultBaseDaoImpl<DoctorRelationLog, Long> implements IDoctorRelationLogDao {

    @Override
    public Page<DoctorRelationLog> getLogByPage(Long doctorId, int page, int num) {
        Page<DoctorRelationLog> logList = super.pagedQuery("from DoctorRelationLog where doctorId=? order by createdAt desc", page, num,
                doctorId);
        return logList;
    }

    @Override
    public DoctorRelationLog getRecentByDoctorId(Long doctorId) {
        List<DoctorRelationLog> logList = super.find("FROM DoctorRelationLog WHERE doctorId = ? order by id DESC", doctorId);
        if (null != logList && !logList.isEmpty()) {
            return logList.get(0);
        }
        return null;
    }
}
