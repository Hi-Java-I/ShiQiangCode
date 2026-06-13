package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.domain.RewardProp;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IRewardPropDao;

@Repository("doctorIRewardPropDao")
public class RewardPropDaoImpl extends DefaultBaseDaoImpl<RewardProp, Long> implements IRewardPropDao {

    @Override
    public Map<Long, RewardProp> getAllRewardProp() {

        List<RewardProp> rewardProps = super.loadAll();

        Map<Long, RewardProp> map = Maps.newHashMap();

        for (RewardProp rewardProp : rewardProps) {

            map.put(rewardProp.getId(), rewardProp);

        }

        return map;

    }

}
