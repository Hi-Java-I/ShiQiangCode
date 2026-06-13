package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.BannerLabel;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IBannerLabelDao;

@Repository
public class BannerLabelDaoImpl extends CompatibleBaseDaoImpl<BannerLabel, Long> implements IBannerLabelDao {

    @Override
    public List<Long> getLabelIds(Long bannerId) {
        String hql = " SELECT labelId FROM BannerLabel WHERE bannerId=? ";
        List<Long> list = super.findForAny(hql, new Object[]{bannerId});
        return list;
    }

}
