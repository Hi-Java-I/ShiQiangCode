package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.BsUserDoctor;

public interface IBsUserDoctorDao extends IEntityDao<BsUserDoctor, Long> {
    /**
     * 根据医生Id获取代表Id
     * @param recommendId
     * @return
     */
    Long getBussinessIdByDoctorId(Long doctorId);    
}