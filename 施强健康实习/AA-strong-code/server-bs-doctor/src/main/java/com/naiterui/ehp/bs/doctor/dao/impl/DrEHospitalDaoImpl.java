package com.naiterui.ehp.bs.doctor.dao.impl;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrEHospital;
import org.slf4j.LoggerFactory;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrEHospitalDao;

/**
 * Created by 王泽浩 on 2016/9/21.
 */
@Repository
public class DrEHospitalDaoImpl extends DefaultBaseDaoImpl<DrEHospital, Long> implements IDrEHospitalDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrEHospitalDaoImpl.class);

    @Override
    public DrEHospital getByDoctorId(Long doctorId) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));
        detachedCriteria.add(Restrictions.eq("valid", 0));
        return super.findByCriteriaUnique(detachedCriteria);
    }
}
