package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.WeixinInfo;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IWeixinInfoDao;

/**
 * 微信信息持久化实现
 * @see DefaultBaseDaoImpl，IWeixinInfoDao

 * @version 2015年6月23日 下午6:29:03 by Amber
 */
@Repository
public class WeixinInfoDao extends DefaultBaseDaoImpl<WeixinInfo,Long> implements IWeixinInfoDao {

    @Override
    public WeixinInfo getWeixinInfo(String unionId, String openId) {
        String hql = "from WeixinInfo w where unionId = ? and openId = ?";
        List<WeixinInfo> results = super.find(hql, new Object[] { unionId, openId });
        int size = results.size();
        return size > 0 ? results.get(size - 1) : null;
    }

}
