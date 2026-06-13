package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignPharmacist;

import java.util.List;

/**
 * @author guoyongxiang
 * @date 2019-07-23 17:37
 * @since 1.0.0
 */
public interface IRecomEsignPharmacistDao extends IEntityDao<RecomEsignPharmacist, Long> {

    /**
     * 根据药师ID获取药师信息
     *
     * @param pharmacistId
     *
     * @return
     */
    RecomEsignPharmacist findByPharmacistId(Long pharmacistId);

    /**
     * 根据用户名获取药师信息
     *
     * @param pharmacistId
     * @param status
     *
     * @return
     */
    RecomEsignPharmacist findByPharmacistIdAndStatus(Long pharmacistId, Integer status);

    /**
     * 根据状态获取药师列表
     *
     * @param status
     * @param type
     * @param limit
     *
     * @return
     */
    List<RecomEsignPharmacist> findAllPharmacistOrderByIdDescLimit(Integer status, Integer type, Integer agencyId,Integer recomType,Integer limit);

    /**
     * 查询所有药师
     * @return
     */
    List<RecomEsignPharmacist> findAllPharmacist();

    /**
     * 查询所有药师
     * @return
     */
    List<RecomEsignPharmacist> findAllUpdateVersionPharmacist();

    /**
     * 查询所有药师
     * @return
     */
    List<RecomEsignPharmacist> findAllListUpdateVersionPharmacist(List<Long> pharmacistIdList);
}
