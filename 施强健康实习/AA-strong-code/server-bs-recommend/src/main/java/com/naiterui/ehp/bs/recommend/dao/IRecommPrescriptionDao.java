package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.RecommPrescription;

/**
 * @author guoyongxiang
 * @date 2019-06-25 10:59
 * @since 1.0.0
 */
public interface IRecommPrescriptionDao extends IEntityDao<RecommPrescription, Long> {

    /**
     * 根据推荐ID 和 type 获取处方文件
     *
     * @param recomId
     * @param type
     *
     * @return
     */
    RecommPrescription findByRecomIdAndType(Long recomId, Integer type);
}
