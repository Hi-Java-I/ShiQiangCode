package com.naiterui.ehp.bs.recommend.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditConfig;
import com.naiterui.ehp.bs.recommend.dao.IRecomAuditConfigDao;

/**
 * @author guoyongxiang
 * @date 2019-06-20 15:33
 * @since 1.0.0
 */
@Repository
public class RecomAuditConfigDaoImpl extends DefaultBaseDaoImpl<RecomAuditConfig, Long> implements IRecomAuditConfigDao {


    @Override
    public RecomAuditConfig getAuditConfig() {
        List<RecomAuditConfig> list = super.findByLimit("from RecomAuditConfig order by id desc", 1);
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
}
