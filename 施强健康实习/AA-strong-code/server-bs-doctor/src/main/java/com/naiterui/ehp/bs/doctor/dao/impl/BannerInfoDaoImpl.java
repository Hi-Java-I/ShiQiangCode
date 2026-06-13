package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.BannerInfo;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.dao.IBannerInfoDao;

/**
 * banner信息Dao

 * @since 2.0.0
 */
@Repository
public class BannerInfoDaoImpl extends DefaultBaseDaoImpl<BannerInfo, Long> implements IBannerInfoDao {

    @Override
    public List<BannerInfo> findByBannerType(Integer bannerType, Integer limit) {
    	String currentTime = DateUtil.getCurrentFormatDateTime();
        String queryHql = " FROM BannerInfo WHERE bannerType = ? AND startTime <= '" + currentTime + "' AND endTime >= '" + currentTime + "'"
        		+ " AND status <> 4 ORDER BY displayOrder ASC, id DESC";
        if (limit != null && limit > 0) {
        	return super.findByPage(queryHql, 1, limit, bannerType);
        } else {
        	return super.find(queryHql, bannerType);
        }
    }

}
