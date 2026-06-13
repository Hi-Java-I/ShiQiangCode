package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrConsult;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrConsultDao;

@Repository
public class DrConsultDaoImpl extends DefaultBaseDaoImpl<DrConsult, Long> implements IDrConsultDao {

    @Override
    public List<DrConsult> getlistByDoctorId(long doctorId) {
        return super.find("from DrConsult where doctorId=? order by week_index asc",doctorId);
    }

    @Override
    public DrConsult getDrConsultByDoctorIdAndWeekIndex(long doctorId, int weekIndex) {
        List<DrConsult> list = super.find("from DrConsult where doctorId=? and weekIndex=? order by week_index asc", doctorId,weekIndex);
        if(list != null && list.size() >0){
            return list.get(0);
        }
        return null;
    }
    
    @Override
    public List<DrConsult> getDoctorConsults(Long doctorId) {
        String hql = "from DrConsult where doctorId = ? order by weekIndex";
        List<DrConsult> result = super.find(hql, doctorId);
        return result;
    }
}
