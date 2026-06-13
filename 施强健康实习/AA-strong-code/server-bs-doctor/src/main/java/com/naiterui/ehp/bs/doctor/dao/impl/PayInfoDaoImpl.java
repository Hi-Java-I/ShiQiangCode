package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PayInfo;
import org.slf4j.LoggerFactory;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPayInfoDao;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
@Repository
public class PayInfoDaoImpl extends DefaultBaseDaoImpl<PayInfo, Long> implements IPayInfoDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(PayInfoDaoImpl.class);

    @Override
    public PayInfo getBayOid(long oid) {

        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        detachedCriteria.add(Restrictions.eq("oid", oid));

        detachedCriteria.add(Restrictions.eq("status", 2));

        List<PayInfo> payInfoList = super.findByCriteria(detachedCriteria);

        if (payInfoList.isEmpty()) {

            return null;

        } else if (payInfoList.size() == 1) {

            return payInfoList.get(0);

        } else {

            LOGGER.warn("通过oid获取pay_info数据查询到多条数据,默认返回第一条信息,oid:{} list:{}", oid, payInfoList);

            return payInfoList.get(0);

        }

    }

}
