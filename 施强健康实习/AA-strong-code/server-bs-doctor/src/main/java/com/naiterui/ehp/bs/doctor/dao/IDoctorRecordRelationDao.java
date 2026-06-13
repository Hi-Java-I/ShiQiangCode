package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;

import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/7/28
 * @Description:
 */
public interface IDoctorRecordRelationDao extends IEntityDao<DrRecordRelation, Long> {

    /**
     * 获取医生互联网医院信息
     * @param doctorId
     * @return
     */
    DrRecordRelation getRecordRelationByDoctorId(Long doctorId);

    /**
     * 获取医生互联网医院信息
     * @param doctorId
     * @return
     */
    List<DrRecordRelation> getRecordRelationByDoctorIds(Set<Long> doctorIds);
}