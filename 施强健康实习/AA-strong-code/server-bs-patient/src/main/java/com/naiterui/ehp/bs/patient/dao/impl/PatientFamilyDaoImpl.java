package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPatientFamilyDao;
import com.naiterui.ehp.bs.patient.domain.PatientFamily;
import com.naiterui.ehp.bs.patient.enums.FamilyRelationEnum;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;

/**
 * 家庭成员持久化实现层

 * @since 2.18
 */
@Repository
public class PatientFamilyDaoImpl extends DefaultBaseDaoImpl<PatientFamily,Long> implements IPatientFamilyDao {

    @Override
    public List<PatientFamily> getFamilyListByPatientId(Long patientId) throws PatientBusinessException {
        String hql = "from PatientFamily  where patientId = ? order by  createdAt desc,id desc";
        List<PatientFamily> familyList = super.find(hql, patientId);
        return familyList;
    }

    @Override
    public PatientFamily getSelfInfo(Long patientId) throws PatientBusinessException {
        Integer selfCode = FamilyRelationEnum.RELATION_ONESELF.getValue();
        String hql = "from PatientFamily  where patientId = ? and relation = ? ";
        List<PatientFamily> familyList = super.find(hql, patientId, selfCode);
        return familyList.size() > 0 ? familyList.get(0) : null;
    }

    @Override
    public PatientFamily getFamilyByNameRelation(String name, Integer relation) throws PatientBusinessException {
        String hql = "from PatientFamily  where name = ? and relation = ? ";
        List<PatientFamily> familyList = super.find(hql, name, relation);
        return familyList.size() > 0 ? familyList.get(0) : null;
    }
}
