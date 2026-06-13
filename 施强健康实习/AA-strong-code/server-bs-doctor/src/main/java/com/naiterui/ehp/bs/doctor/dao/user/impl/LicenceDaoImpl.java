package com.naiterui.ehp.bs.doctor.dao.user.impl;

import com.google.common.collect.Lists;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bs.doctor.dao.user.ILicenceDao;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 医生认证信息
 * @Description 概述

 * @version 2015年6月24日 下午4:39:44 by chenlin
 */
@Repository
public class LicenceDaoImpl extends DefaultBaseDaoImpl<Licence, Long> implements ILicenceDao {

    @Override
    public Licence getLicenceByType(long doctorId, int type) {
        String hql = "from Licence where doctorId=? and type = ?";
        List<Licence> licences = super.find(hql, doctorId, type);
        return (licences == null || licences.size() == 0) ? null : licences.get(0);
    }

    @Override
    public Map<Integer,Licence> getLicenceByDoctorId(long doctorId, Integer... types) {

        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));

        detachedCriteria.add(Restrictions.in("type", Lists.newArrayList(types)));

        // 查询资质
        List<Licence> licences = super.findByCriteria(detachedCriteria);
        // map返回结果
        Map<Integer, Licence> result = new HashMap<>();
        for (Licence licence : licences) {
            if (licence == null) {
                continue;
            }
            result.put(licence.getType(), licence);
        }
        return result;

    }


}
