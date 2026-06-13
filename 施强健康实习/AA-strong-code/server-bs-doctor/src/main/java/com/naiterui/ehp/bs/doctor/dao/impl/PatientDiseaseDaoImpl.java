package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientDisease;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPatientDiseaseDao;

/**
 * 医生对患者备注的病情操作dao
 * @Description

 * @version 2017年6月11日 by wangchuan
 */
@Repository
public class PatientDiseaseDaoImpl extends DefaultBaseDaoImpl<PatientDisease, Long> implements IPatientDiseaseDao {

    @Override
    public PatientDisease getRemarkDisease(Long doctorId, Long patientId) {
        String hql = "from PatientDisease where doctorId=? and patientId=?";
        List<PatientDisease> diseaseList = super.find(hql, doctorId, patientId);
        if (diseaseList != null && diseaseList.size() > 0) {
            return diseaseList.get(0);
        }
        return null;
    }

}
