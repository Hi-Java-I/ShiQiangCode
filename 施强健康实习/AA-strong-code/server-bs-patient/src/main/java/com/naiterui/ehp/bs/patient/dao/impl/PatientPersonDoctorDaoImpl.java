package com.naiterui.ehp.bs.patient.dao.impl;

import cn.hutool.core.util.ArrayUtil;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bp.domain.PatientPersonDoctorPK;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.patient.dao.IPatientPersonDoctorDao;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Created by 王泽浩 on 16/8/1.
 */
@Repository
public class PatientPersonDoctorDaoImpl extends DefaultBaseDaoImpl<PatientPersonDoctor, PatientPersonDoctorPK> implements IPatientPersonDoctorDao {

    @Override
    public List<PatientPersonDoctor> getDoctorBindPatients(Long doctorId, Integer relationFlag) {
        if (relationFlag != null) {
            String hql = "FROM PatientPersonDoctor WHERE personPK.doctorId=? and relationFlag =? order by createAt ASC";
            List<PatientPersonDoctor> ppdList = super.find(hql, doctorId, relationFlag);
            return ppdList;
        }
        String hql = "FROM PatientPersonDoctor WHERE personPK.doctorId=? order by createAt ASC";
        List<PatientPersonDoctor> ppdList = super.find(hql, doctorId);
        return ppdList;
    }

    @Override
    public List<PatientPersonDoctor> getPersonPatientBindDoctor(Long patientId) {
        String hql = "FROM PatientPersonDoctor WHERE personPK.patientId=? order by createAt ASC";
        List<PatientPersonDoctor> ppdList = super.find(hql, patientId);
        return ppdList;
    }

	@Override
	public List<PatientPersonDoctor> getPatientDoctorRelation(Long doctorId, Long patientId, Integer relationFlag) {
		String hql = "from PatientPersonDoctor where personPK.doctorId =? "
				+ "and personPK.patientId =? and relationFlag =? order by createAt ASC";
        return super.find(hql, doctorId,patientId,relationFlag);
	}

    @Override
    public List<PatientPersonDoctor> getPatientDoctorRelation(Long patientId, Long doctorId) {
        String hql = "from PatientPersonDoctor where personPK.patientId =? "
                + "and personPK.doctorId =? order by createAt ASC";
        return super.find(hql, patientId, doctorId);
    }


    @Override
    public List<PatientPersonDoctor> getPatientDoctorRelationByUserCenter(List<Long> patientIds, Long doctorId) {
        String patiendIdStr = StringUtil.convertCollection(patientIds);
        String hql = "from PatientPersonDoctor where personPK.patientId in ("+ patiendIdStr +")"
                + "and personPK.doctorId =? order by createAt ASC";
        return super.find(hql, doctorId);
    }

    @Override
    public List<PatientPersonDoctor> patientDoctorRelation(Long ucDoctorId, Long ucPatientId, Integer relationFlag) {
        String hql = "from PatientPersonDoctor where ucDoctorId =? "
                + "and ucPatientId =? and relationFlag =? order by createAt ASC";
        return super.find(hql, ucDoctorId, ucPatientId, relationFlag);
    }

    @Override
    public boolean existPatientDoctorRelation(Long ucPatientId) {
        String hql = "FROM PatientPersonDoctor WHERE ucPatientId=?";
        List<PatientPersonDoctor> resultList = super.find(hql, ucPatientId);
        return !CollectionUtils.isEmpty(resultList);
    }

    @Override
    public boolean existPatientDoctorRelation(Long ucPatientId, Long ucDoctorId) {
        String hql = "FROM PatientPersonDoctor WHERE ucPatientId=? and ucDoctorId=?";
        List<PatientPersonDoctor> resultList = super.find(hql, ucPatientId, ucDoctorId);
        return !CollectionUtils.isEmpty(resultList);
    }

    @Override
    public PatientPersonDoctor getLatestDoctor(Long ucPatientId, Integer relationFlag) {
        String hql = "FROM PatientPersonDoctor WHERE ucPatientId=? and relationFlag =? order by createAt DESC";
        List<PatientPersonDoctor> patientPersonDoctors = super.find(hql, ucPatientId, relationFlag);
        return CollectionUtils.isEmpty(patientPersonDoctors) ? null : patientPersonDoctors.get(0);
    }

    @Override
    public PatientPersonDoctor getLatestDoctor(Long ucPatientId, Integer relationFlag,List<Integer> sourceList) {
        if (CollectionUtils.isEmpty(sourceList))return null;
        String sourceListStr = StringUtil.convertCollection(sourceList);
        String hql = "FROM PatientPersonDoctor WHERE ucPatientId=? and relationFlag =? and source  in ("+ sourceListStr +")" +" order by createAt DESC";
        List<PatientPersonDoctor> patientPersonDoctors = super.find(hql, ucPatientId, relationFlag);
        return CollectionUtils.isEmpty(patientPersonDoctors) ? null : patientPersonDoctors.get(0);
    }

    @Override
    public List<Long> getPatientBindDoctorUcUserId(Long ucPatientId) {
        String hql = "FROM PatientPersonDoctor WHERE ucPatientId = ? and relationFlag = 0";
        List<PatientPersonDoctor> resultList = super.find(hql, ucPatientId);
        return CollectionUtils.isEmpty(resultList) ? Collections.emptyList(): resultList
                .stream()
                .map(PatientPersonDoctor::getUcDoctorId)
                .collect(Collectors.toList());
    }
}
