/**
* 
*/
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.Date;
import java.util.List;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrPatientRemarkDao;

/**
 * @Description 患者备注信息Dao

 * @since 1.5
 */
@Repository
public class DrPatientRemarkDaoImpl extends DefaultBaseDaoImpl<DrPatientRemarkname, Long> implements IDrPatientRemarkDao {

    @Override
    public int updateRemarknameByHql(Long doctorId, Long patientId, String remarkName) {
        String sql = "update dr_patient_remarkname remarkname set remarkname.remark_name=?,remarkname.changed_at=? "
                + " where remarkname.doctor_id=? and remarkname.patient_id=? ";
        return super.executeSQLResult(sql, remarkName, new Date(), doctorId, patientId);
    }

    /**
     * 读取备注信息
     * @Description
     * @param doctorId
     * @param patientId
     * @return
     * @History 2017年6月13日 by wangchuan
     */
    @Override
    public DrPatientRemarkname getRemarkname(Long doctorId, Long patientId) {
        String queryHql = " FROM DrPatientRemarkname WHERE doctorId=? AND patientId=?";
        List<DrPatientRemarkname> resultList = super.find(queryHql, doctorId, patientId);
        if (null != resultList && !resultList.isEmpty()) {
            return resultList.get(0);
        }
        return null;
    }

    /**
     *
     *  获取备注信息
     * @param doctorId  医生ID
     * @param patientId 患者ID
     * @param patientProfileId  就诊人ID
     * @return {@link DrPatientRemarkname }
     */
    @Override
    public DrPatientRemarkname getRemarkInfoAndPatientProfileId(Long doctorId, Long patientId, Long patientProfileId) {
        String queryHql = " FROM DrPatientRemarkname WHERE doctorId=? AND patientId=? AND patientProfileId=?";
        List<DrPatientRemarkname> resultList = super.find(queryHql, doctorId, patientId, patientProfileId);
        if (null != resultList && !resultList.isEmpty()) {
            return resultList.get(0);
        }
        return null;
    }

    @Override
    public List<DrPatientRemarkname> getRemarkInfoList(Long doctorId, List<Long> patientIds) {
        String hql = " from DrPatientRemarkname dd where dd.doctorId = ? ";
        /* 如果患者id不为空 */
        if (patientIds != null && patientIds.size() > 0) {
            hql += " and dd.patientId in (" + StringUtil.convertListToStr(patientIds) + ")";
        }
        return super.find(hql, doctorId);
    }

    @Override
    public void remove(Long doctorId, Long patientId) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));
        detachedCriteria.add(Restrictions.eq("patientId", patientId));
        DrPatientRemarkname patientRemarkname = super.findByCriteriaUnique(detachedCriteria);
        if (patientRemarkname != null) {
            super.remove(patientRemarkname);
        }
    }

    @Override
    public List<DrPatientRemarkname> getRemarkInfoListByUcIds(Long ucDoctorId, List<Long> ucPatientIds) {
        String hql = " from DrPatientRemarkname dd where dd.ucDoctorId = ? ";
        /* 如果患者id不为空 */
        if (ucPatientIds != null && ucPatientIds.size() > 0) {
            hql += " and dd.ucPatientId in (" + StringUtil.convertListToStr(ucPatientIds) + ")";
        }
        return super.find(hql, ucDoctorId);
    }

    @Override
    public DrPatientRemarkname getRemarkInfoByPatientProfileId(Long doctorId, Long patientId, Long patientProfileId) {
        String queryHql = " FROM DrPatientRemarkname WHERE doctorId=? AND patientId=? AND patient_profile_id = ?";
        List<DrPatientRemarkname> resultList = super.find(queryHql, doctorId, patientId,patientProfileId);
        if (null != resultList && !resultList.isEmpty()) {
            return resultList.get(0);
        }
        return null;
    }


}
