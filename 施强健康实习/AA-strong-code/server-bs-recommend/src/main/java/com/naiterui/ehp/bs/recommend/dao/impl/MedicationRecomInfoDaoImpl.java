package com.naiterui.ehp.bs.recommend.dao.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;

import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐用药处方信息DAO
 *
 * @author wangchuan
 * @Date 2017年7月28日
 * @since V2.9.0
 */
@Repository
public class MedicationRecomInfoDaoImpl extends DefaultBaseDaoImpl<DrMedicationRecomInfo, Long> implements IMedicationRecomInfoDao {

    private static final Logger log = LoggerFactory.getLogger(MedicationRecomInfoDaoImpl.class);

    @Override
    public DrMedicationRecomInfo getRecomInfoByRecomId(Long recommendId) {
        String hql = " from DrMedicationRecomInfo where recommendId=? ";
        List<DrMedicationRecomInfo> list = super.find(hql, recommendId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }


    @Override
    public DrMedicationRecomInfo getRecomInfoByRecomIdWrite(Long recommendId) {
        return this.getRecomInfoByRecomId(recommendId);
    }

    /**
     * @param recommendIdSet
     *
     * @return
     *
     * @Date 2017年12月20日
     * @see IMedicationRecomInfoDao#getRecomInfoByRecomIds(java.util.Set)
     * @since 2.14
     */
    @Override
    public List<DrMedicationRecomInfo> getRecomInfoByRecomIds(Set<Long> recommendIdSet) {
        if (CollectionUtils.isNotEmpty(recommendIdSet)) {
            String idsStr = StringUtil.convertCollection(recommendIdSet);
            return super.find("from DrMedicationRecomInfo where recommendId in (" + idsStr + ")");
        }
        return new ArrayList<>();
    }

    @Override
    public Map<Long, DrMedicationRecomInfo> getRecomInfoMap(Set<Long> recomIds) {
        if (CollectionUtils.isNotEmpty(recomIds)) {
            String idsStr = StringUtil.convertCollection(recomIds);
            List<DrMedicationRecomInfo> lists = super.find("from DrMedicationRecomInfo where recommendId in (" + idsStr + ")");
            return lists.stream().collect(Collectors.toMap(DrMedicationRecomInfo::getRecommendId, o -> o));
        }
        return new HashMap<>();
    }

    @Override
    public void updateRecomInfoPharmacist(Long recomId, String pharmacistName) {
        String sql = "update dr_medication_recom_info set pharmacist_name=?, changed_at=now()  " +
                " where recommend_id=?";
        super.executeSQL(sql, pharmacistName, recomId);
    }

    @Override
    public void updateDoctorSignStatus(Long recomId, Integer status, Date signTime) {
        if (signTime == null) {
            String sql = "update dr_medication_recom_info set doctor_sign_status=?, changed_at=now(),changed_by='signCallback' " +
                    "where recommend_id=?";
            super.executeSQL(sql, status, recomId);
        } else {
            String sql = "update dr_medication_recom_info set doctor_sign_status=?, doctor_sign_time=?, changed_at=now(),changed_by='signCallback' " +
                    "where recommend_id=?";
            super.executeSQL(sql, status, signTime, recomId);
        }
    }

    @Override
    public void batchUpdateDoctorSignStatus(List<Long> recomIds, Integer status, Date signTime) {
        if (CollUtil.isEmpty(recomIds)) {
            log.error("batchUpdateDoctorSignStatus recomIds is empty");
            return;
        }
        String idList = recomIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        if (Objects.isNull(signTime)) {
            String sql = "update dr_medication_recom_info set doctor_sign_status=?, changed_at=now(), changed_by='signCallback' " +
                    "where recommend_id in (" + idList + ")";
            super.executeSQL(sql, status);
        } else {
            String sql = "update dr_medication_recom_info set doctor_sign_status=?, doctor_sign_time=?, changed_at=now(), changed_by='signCallback' " +
                    "where recommend_id in (" + idList + ")";
            super.executeSQL(sql, status, signTime);
        }
    }

    @Override
    public void updatePharmacistSignStatus(Long recomId, Integer status, Date signTime) {
        if (signTime == null) {
            String sql = "update dr_medication_recom_info set pharmacist_sign_status=?, changed_at=now()," +
                    "changed_by='signCallback' where recommend_id=?";
            super.executeSQL(sql, status, recomId);
        } else {
            String sql = "update dr_medication_recom_info set pharmacist_sign_status=?, pharmacist_sign_time=?, changed_at=now()," +
                    "changed_by='signCallback' where recommend_id=?";
            super.executeSQL(sql, status, signTime, recomId);
        }
    }

    @Override
    public Long countByDoctorIdAndCheckingStatusIn(Long doctorId, List<Integer> checkingStatus) {
        return super.getCount(" from DrMedicationRecomInfo where doctorId = ? and checkingStatus in (" +
                StringUtil.convertListToStr(checkingStatus) + ")", doctorId);
    }

    @Override
    public Long countByDoctorIdAndCheckingStatus(Long doctorId, Integer checkingStatus) {
        return super.getCount(" from DrMedicationRecomInfo where doctorId = ? and checkingStatus = ?", doctorId, checkingStatus);
    }

    @Override
    public void updatePatientIdByRecomIds(List<Long> recomIds, Long patientId, Long ucPatientId, String patientName, Integer patientAge, Integer patientGender) {
        if (CollUtil.isEmpty(recomIds)) {
            log.error("updatePatientIdByRecomIds recomIds is empty");
            return;
        }
        StringBuilder setClause = new StringBuilder("patient_id=?, uc_patient_id=?, changed_at=now()");
        List<Object> params = new ArrayList<>();
        Collections.addAll(params, patientId, ucPatientId);
        if (StrUtil.isNotEmpty(patientName)) {
            setClause.append(", patient_name=?");
            params.add(patientName);
        }
        if (ObjectUtil.isNotEmpty(patientAge) && patientAge > 0) {
            setClause.append(", patient_age=?");
            params.add(patientAge);
        }
        if (ObjectUtil.isNotEmpty(patientGender) && ObjectUtil.notEqual(2, patientGender)) {
            setClause.append(", patient_gender=?");
            params.add(patientGender);
        }
        String placeholders = recomIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));
        params.addAll(recomIds);
        String sql = "UPDATE dr_medication_recom_info SET " + setClause +
                " WHERE recommend_id IN (" + placeholders + ")";
        super.executeSQL(sql, params.toArray());
    }
}
