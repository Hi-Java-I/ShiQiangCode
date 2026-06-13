package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditConfig;

/**
 * @author guoyongxiang
 * @date 2019-06-20 15:31
 * @since 1.0.0
 */
public interface IRecomAuditConfigDao extends IEntityDao<RecomAuditConfig, Long> {

    /**
     * 获取当前开关设置(最后一条)
     *
     * @return
     */
    RecomAuditConfig getAuditConfig();

}
