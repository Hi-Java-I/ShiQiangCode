package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.BannerLabel;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * <p>Description: 活动-医生标签dao</p>
 * @author xudong

 * @date 2017年11月24日
 * @since 1.0.0
 */
public interface IBannerLabelDao extends IEntityDao<BannerLabel, Long> {

    /**
     * 根据活动id查询医生标签
     * @Description
     * @param bannerId
     * @return
     */
    List<Long> getLabelIds(Long bannerId);
}
