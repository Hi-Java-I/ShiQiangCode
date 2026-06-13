/**
 *
 */
package com.naiterui.ehp.bs.recommend.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomGroup;
import com.naiterui.ehp.bs.recommend.dao.IChineseCustomGroupDao;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * @author Ldl
 * @since 1.0.0
 */
@Repository
public class ChineseCustomGroupDaoImpl extends DefaultBaseDaoImpl<ChineseCustomGroup, Long> implements IChineseCustomGroupDao {

    @Override
    public ChineseCustomGroup findByDoctorIdAndGroupName(Long doctorId, String groupName) {
        DetachedCriteria criteria = this.createDetachedCriteria();
        criteria.add(Restrictions.eq("doctorId", doctorId));
        criteria.add(Restrictions.eq("groupName", groupName));
        criteria.add(Restrictions.eq("invalid", 0));
        return super.findByCriteriaUnique(criteria);
    }

    @Override
    public List<ChineseCustomGroup> list(Long doctorId) {
        DetachedCriteria criteria = this.createDetachedCriteria();
        criteria.add(Restrictions.eq("doctorId", doctorId));
        criteria.add(Restrictions.eq("invalid", 0));
        criteria.addOrder(Order.desc("createdAt"));
        return super.findByCriteria(criteria);
    }

    @Override
    public List<ChineseCustomGroup> listByGroupIds(Set<Long> groupIds) {
        DetachedCriteria criteria = this.createDetachedCriteria();
        criteria.add(Restrictions.in("id", groupIds));
        criteria.add(Restrictions.eq("invalid", 0));
        criteria.addOrder(Order.desc("createdAt"));
        return super.findByCriteria(criteria);
    }
}
