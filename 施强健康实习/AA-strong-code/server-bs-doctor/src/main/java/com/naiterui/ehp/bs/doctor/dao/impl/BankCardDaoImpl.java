package com.naiterui.ehp.bs.doctor.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.BankCard;
import com.naiterui.ehp.bs.doctor.dao.IBankCardDao;

/**
 * @author gaoliangliang
 * @date 2020/6/11 1:33 下午
 * @since 1.0.0
 */
@Repository
public class BankCardDaoImpl extends DefaultBaseDaoImpl<BankCard, Long> implements IBankCardDao {
}
