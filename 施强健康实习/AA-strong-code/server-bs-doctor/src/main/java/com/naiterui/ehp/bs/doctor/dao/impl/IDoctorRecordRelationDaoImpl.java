package com.naiterui.ehp.bs.doctor.dao.impl;

import com.google.common.collect.Lists;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bs.doctor.dao.IDoctorRecordRelationDao;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/8/1
 * @Description:
 */
@Repository
public class IDoctorRecordRelationDaoImpl extends DefaultBaseDaoImpl<DrRecordRelation, Long> implements IDoctorRecordRelationDao {
    @Override
    public DrRecordRelation getRecordRelationByDoctorId(Long doctorId) {
        List<DrRecordRelation> drRecordRelations = super.find(" FROM DrRecordRelation WHERE doctor_id = ? ORDER BY created_at DESC", doctorId);
        if(CollectionUtils.isNotEmpty(drRecordRelations)){
            return drRecordRelations.get(0);
        }
        return null;
    }

    @Override
    public List<DrRecordRelation> getRecordRelationByDoctorIds(Set<Long> doctorIds) {
        if (CollectionUtils.isEmpty(doctorIds)) {
            return Lists.newArrayList();
        }
        String join = StringUtils.join(doctorIds, ",");
        List<DrRecordRelation> drRecordRelations = this.find("FROM DrRecordRelation WHERE doctor_id in (" + join + ")");
        if(CollectionUtils.isEmpty(drRecordRelations)){
            return new ArrayList<>(0);
        }
        return drRecordRelations;
    }
}