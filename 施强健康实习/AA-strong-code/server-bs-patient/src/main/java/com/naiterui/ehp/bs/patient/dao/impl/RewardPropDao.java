package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.RewardProp;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IRewardPropDao;

/**
 * 打赏物品信息持久化实现
 * @author xuchong
 * @since 1.0.0
 * @version 2016年6月15日 下午14:57:12 by kumu
 */
@Repository
public class RewardPropDao extends DefaultBaseDaoImpl<RewardProp,Long> implements IRewardPropDao {

    @Override
    public List<RewardProp> getAllRewardProp() {
        String hql = "from RewardProp rewardProp order by rewardProp.price asc";
        return super.find(hql);
    }

    @Override
    public List<RewardProp> getRewardByIds(String ids) {
        String hql = "from RewardProp where id in (" + ids + ")";
        return super.find(hql);
    }

}
