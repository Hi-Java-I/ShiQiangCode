package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Property;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrAccountOperateLog;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrAccountOperateLogDao;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
@Repository
public class DrAccountOperateLogDaoImpl extends DefaultBaseDaoImpl<DrAccountOperateLog, Long> implements IDrAccountOperateLogDao {

    @Override
    public DrAccountOperateLog getLastRejected(long doctorId) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));
        detachedCriteria.addOrder(Property.forName("createdAt").desc());
        List<DrAccountOperateLog> list = super.findByCriteria(detachedCriteria);
        if (list.isEmpty()) {
            return null;
        }

        return list.get(0);
    }

}
