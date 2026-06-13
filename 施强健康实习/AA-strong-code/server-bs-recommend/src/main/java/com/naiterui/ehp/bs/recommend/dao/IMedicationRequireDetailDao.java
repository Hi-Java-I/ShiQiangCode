package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequireDetail;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IMedicationRequireDetailDao extends IEntityDao<MedicationRequireDetail, Long> {

    /**
     * 根据求药ID获取求药详情
     *x
     * @param requireId
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年4月20日
     * @since 2.3.0
     */
    List<MedicationRequireDetail> getDetailsByRequireId(Long requireId);

    /**
     * 根据求药ID查询求药详情map
     * MedicationRequireDetailDaoImpl.getrequireDetails()
     *
     * @param requireIds
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年4月20日
     * @since 2.3.0
     */
    Map<Long, List<MedicationRequireDetail>> getrequireDetails(Set<Long> requireIds);

    List<MedicationRequireDetail> findByRequireIdIn(List<Long> requireIds);

    List<MedicationRequireDetail> findByRecommendId(Long recommendId);
}