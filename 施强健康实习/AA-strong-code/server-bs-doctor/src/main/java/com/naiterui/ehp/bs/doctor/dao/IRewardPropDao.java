package com.naiterui.ehp.bs.doctor.dao;

import java.util.Map;

import com.naiterui.ehp.bp.domain.RewardProp;

/**
 * 打赏信息dao

 * @version 2016年7月27日 下午4:09:43
 */
public interface IRewardPropDao {

    Map<Long, RewardProp> getAllRewardProp();
}
