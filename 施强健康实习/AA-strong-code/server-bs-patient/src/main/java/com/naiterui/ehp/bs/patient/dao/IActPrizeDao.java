package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.activity.ActPrize;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IActPrizeDao extends IEntityDao<ActPrize,Long> {
    /**
     * 根据奖品编号查询奖品
     * @param code
     * @return
     */
    ActPrize getActPrizeByCode(String code);
}
