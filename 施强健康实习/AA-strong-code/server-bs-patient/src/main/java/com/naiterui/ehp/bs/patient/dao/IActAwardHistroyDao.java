package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.activity.ActAwardHistory;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IActAwardHistroyDao extends IEntityDao<ActAwardHistory,Long> {

    ActAwardHistory getActAwardHistoryByOpenId(String openId);

}
