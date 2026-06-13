package com.naiterui.ehp.bs.doctor.dao;


import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;

import java.util.List;

/**
 * @Description 医生患者关系表操作

 * @version 2018-8-17
 */
public interface IPatientPersonDao extends IEntityDao<Long,PatientPersonDoctor> {

    /**
     *
     * 功能描述: 根据医生id获取患者数量
     *
     * @param:
     * @return:

     * @date: 2018/8/17 11:23
     * @since 1.0
     */
    Integer getPatientCount(Long doctorId);


    /**
     * 批量获取患者Id
     * @param doctorId
     * @return
     */
    List<Integer> getPatientId(Long doctorId);
}
