package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.DrBeforePassword;

/**
 * @author guoyongxiang
 * @date 2019-06-22 14:52
 * @since 1.0.0
 */
public interface IBeforePasswordDao extends IEntityDao<DrBeforePassword, Long> {

    /**
     * 获取最近密码列表
     * @param userId
     * @param limit
     * @return
     */
    List<DrBeforePassword> findLastBeforePasswordLimit(Long userId, int limit);
}
