package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IBeforePasswordDao;
import com.naiterui.ehp.bs.doctor.domain.DrBeforePassword;

/**
 * @author guoyongxiang
 * @date 2019-06-22 14:56
 * @since 1.0.0
 */
@Repository
public class BeforePasswordDaoImpl extends DefaultBaseDaoImpl<DrBeforePassword, Long> implements IBeforePasswordDao {


    @Override
    public List<DrBeforePassword> findLastBeforePasswordLimit(Long userId, int limit) {
        return super.findByLimit("from DrBeforePassword where userId=? order by createdAt desc", limit, userId);
    }
}
