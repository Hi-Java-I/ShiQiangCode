package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.activity.ActWxUser;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IActWxUserDao;

/**
 * 微信活动用户持久化实现
 * @author yangyong
 */
@Repository
public class ActWxUserDaoImpl extends DefaultBaseDaoImpl<ActWxUser,Long> implements IActWxUserDao {
    @Override
    public ActWxUser getActWxUserByOpenId(String openId) {
        String hql = "from ActWxUser where openId = ?";
        List<ActWxUser> result = super.find(hql, openId);
        return result.size() > 0 ? result.get(0) : null;
    }

}
