package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.activity.ActWxUser;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 微信活动用户持久化接口
 * @author yangyong
 */
public interface IActWxUserDao extends IEntityDao<ActWxUser,Long> {

    /**
     * 根据openId查询微信活动用户
     * @param openId
     * @return
     */
    ActWxUser getActWxUserByOpenId(String openId);
}
