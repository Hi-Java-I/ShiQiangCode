package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrBayConsult;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrBayConsultDao;

@Repository
public class DrBayConsultDaoImpl extends DefaultBaseDaoImpl<DrBayConsult, Long> implements IDrBayConsultDao {

    @Override
    public List getlistByDoctorId(long doctorId){
        return super.find("from DrBayConsult where doctorId=? order by week_index asc",doctorId);
    }


    @Override
    public DrBayConsult getDrBayConsultByDoctorIdAndWeekIndex(long doctorId, int weekIndex) {
        List<DrBayConsult> list = super.find("from DrBayConsult where doctorId=? and weekIndex=? order by week_index asc", doctorId,weekIndex);
        if(list != null && list.size() >0){
            return list.get(0);
        }
        return null;
    }
    
    @Override
    public List<DrBayConsult> getDoctorBayConsults(Long doctorId) {
        String hql = "from DrBayConsult where doctorId = ? order by weekIndex";
        List<DrBayConsult> result = super.find(hql, doctorId);
        return result;
    }


    @Override
    public void saveBatch(Long doctorId,String week, String everyTime) {
        if(StringUtils.isNoneBlank(week)&&StringUtils.isNoneBlank(everyTime)){
            String[] weekIndexs = week.split(",");
            for(String index:weekIndexs){
                DrBayConsult consult = new DrBayConsult();
                consult.setDoctorId(doctorId);
                consult.setWeekIndex(Integer.parseInt(index));
                consult.setWork(everyTime);
                super.save(consult);
            }
        }
    }
 
}
