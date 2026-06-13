package com.naiterui.ehp.bs.doctor.dao.impl;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.Reward;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IRewardDao;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
@Repository("doctorIRewardDao")
public class RewardDaoImpl extends DefaultBaseDaoImpl<Reward, Long> implements IRewardDao {

    /**
     * 会话有效
     */
    private static final Integer REWARD_EFFECTIVE_STAUTS = 2;

    @Override
    public Reward getByConsultId(long consultSessionId) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("consultSessionId", consultSessionId));
        detachedCriteria.add(Restrictions.eq("status", REWARD_EFFECTIVE_STAUTS));
        return super.findByCriteriaUnique(detachedCriteria);
    }

}
