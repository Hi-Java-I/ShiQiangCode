package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPatientPersonDao;
import org.springframework.stereotype.Repository;

import java.util.List;


/**

 * Date:2018/8/17
 * Time:11:24
 */
@Repository
public class PatientPersionDaoImpl extends DefaultBaseDaoImpl<Long, PatientPersonDoctor> implements
        IPatientPersonDao {
    /**
     *
     * 功能描述: 根据医生id获取患者数量
     *
     * @param: [doctorId]
     * @return: java.lang.Integer

     * @date: 2018/8/17 11:26
     * @since 1.0
     */
    @Override
    public Integer getPatientCount(Long doctorId) {
        String querySql = "select * FROM patient_personal_doctor WHERE relation_flag = 0 and doctor_id ="
                + doctorId;
        return super.findBySQLQuery(querySql).size();
    }

    /**
     *
     * 功能描述: 根据医生id获取患者数量
     *
     * @param: [doctorId]
     * @return: java.lang.Integer

     * @date: 2018/8/17 11:26
     * @since 1.0
     */
    @Override
    public List<Integer> getPatientId(Long doctorId) {
        String querySql = "select patient_id FROM patient_personal_doctor WHERE relation_flag = 0 and doctor_id ="
                + doctorId;
        return super.findBySQLQuery(querySql);
    }
}
