package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.Reward;

/**
 * 打赏信息
 * @author 王泽浩
 * @since 1.0.0
 */
public interface IRewardDao {

    /**
     * 通过会话ID获取打赏信息
     * @param consultSessionId 会话ID
     * @return 本次会话打赏信息
     */
    Reward getByConsultId(long consultSessionId);
}
