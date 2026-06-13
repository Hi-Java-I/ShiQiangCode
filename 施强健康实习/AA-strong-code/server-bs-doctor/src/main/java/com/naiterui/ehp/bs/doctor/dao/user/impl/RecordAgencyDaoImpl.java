package com.naiterui.ehp.bs.doctor.dao.user.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.record.RecordAgency;
import com.naiterui.ehp.bs.doctor.dao.user.IRecordAgencyDao;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Property;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
@Repository
public class RecordAgencyDaoImpl extends DefaultBaseDaoImpl<RecordAgency, Integer> implements IRecordAgencyDao {

    @Override
    public RecordAgency get(int id) {
        return super.get(id);
    }

    @Override
    public RecordAgency getRecordAgencyMaxLevel(List<Integer> ids) {

        if (ids == null || ids.isEmpty()) {
            return null;
        }

        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        detachedCriteria.add(Restrictions.in("id", ids));

        detachedCriteria.addOrder(Property.forName("level").desc());

        List<RecordAgency> recordAgencyList = super.findByCriteria(detachedCriteria);

        if (recordAgencyList.isEmpty()) {

            return null;

        } else {

            return recordAgencyList.get(0);

        }

    }

    @Override
    public List<RecordAgency> findAllAgencysSorted() {
        String hql = "from RecordAgency order by level desc";
        List<RecordAgency> agencies = super.find(hql);
        return agencies;
    }

}
