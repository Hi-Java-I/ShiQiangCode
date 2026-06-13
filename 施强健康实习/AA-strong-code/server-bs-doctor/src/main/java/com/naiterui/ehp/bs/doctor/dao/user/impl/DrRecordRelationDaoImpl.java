package com.naiterui.ehp.bs.doctor.dao.user.impl;

import java.util.List;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.user.IDrRecordRelationDao;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
@Repository
public class DrRecordRelationDaoImpl extends DefaultBaseDaoImpl<DrRecordRelation, Long> implements IDrRecordRelationDao {

    @Override
    public List<DrRecordRelation> getByDoctorId(long doctorId) {

        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));

        return super.findByCriteria(detachedCriteria);

    }

}
