package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.activity.ActAwardHistory;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IActAwardHistroyDao;

@Repository
public class ActAwardHistoryDaoImpl extends DefaultBaseDaoImpl<ActAwardHistory,Long> implements IActAwardHistroyDao {

    @Override
    public ActAwardHistory getActAwardHistoryByOpenId(String openId) {
        String hql = "from ActAwardHistory where openId = ?";
        List<ActAwardHistory> result = super.find(hql, openId);
        return result.size() > 0 ? result.get(0) : null;
    }

}
