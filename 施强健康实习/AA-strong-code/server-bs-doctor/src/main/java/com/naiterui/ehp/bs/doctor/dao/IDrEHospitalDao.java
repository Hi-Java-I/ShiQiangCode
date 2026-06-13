package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrEHospital;

/**
 * Created by 王泽浩 on 2016/9/21.
 */
public interface IDrEHospitalDao {

    /**
     * 通过医生ID获取医生是否有结算主体
     * @param doctorId
     * @return
     */
    DrEHospital getByDoctorId(Long doctorId);

}
