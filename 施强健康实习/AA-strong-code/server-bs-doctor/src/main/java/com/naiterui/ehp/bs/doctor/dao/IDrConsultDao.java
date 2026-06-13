package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrConsult;
import com.naiterui.common.repository.hibernate.IEntityDao;


public interface IDrConsultDao extends IEntityDao<DrConsult, Long> {

    List<DrConsult> getlistByDoctorId(long doctorId);

    DrConsult getDrConsultByDoctorIdAndWeekIndex(long doctorId, int weekIndex);
    
    /**
     * <根据医生id，查询医生的门诊时间>
     *
     * @param doctorId
     * @return List<DrConsult> <返回值描述>
     * @Throws 异常信息
     * @History 2015年7月5日 下午9:47:56 by chenlin
     */
    List<DrConsult> getDoctorConsults(Long doctorId);

}