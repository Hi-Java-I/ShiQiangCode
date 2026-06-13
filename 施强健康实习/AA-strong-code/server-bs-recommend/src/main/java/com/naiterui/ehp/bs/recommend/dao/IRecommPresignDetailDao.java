/**
 *
 */
package com.naiterui.ehp.bs.recommend.dao;

import java.util.List;

import com.naiterui.ehp.bs.recommend.bean.RecommPrescription;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * @author Ldl
 * @since 1.0.0
 */
public interface IRecommPresignDetailDao extends IEntityDao<RecommPrescription, Long> {

    /**
     * 根据预签署ID查询预签署明细
     *
     * @return
     *
     * @Author Ldl
     * @Date 2017年8月7日
     * @since 1.0.0
     */
    List<RecommPrescription> findPresignDetailInOneRecomm(Long recommId);

}
