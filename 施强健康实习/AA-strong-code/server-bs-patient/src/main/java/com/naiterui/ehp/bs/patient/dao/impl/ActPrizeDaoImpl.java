package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.activity.ActPrize;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IActPrizeDao;

@Repository
public class ActPrizeDaoImpl extends DefaultBaseDaoImpl<ActPrize,Long> implements IActPrizeDao {

    @Override
    public ActPrize getActPrizeByCode(String code) {
        String hql = "from ActPrize where code = ?";
        List<ActPrize> result = super.findByLock(hql, code);
        return result.size() > 0 ? result.get(0) : null;
    }

}
