package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.BannerInfo;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * banner信息Dao
 */
public interface IBannerInfoDao extends IEntityDao<BannerInfo, Long> {

    /**
     * 根据banner类型获取banner集合
     */
    List<BannerInfo> findByBannerType(Integer bannerType, Integer limit);

}
