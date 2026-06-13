package com.naiterui.ehp.bs.recommend.dao;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;

public interface IMedicationRecomDetailDao extends IEntityDao<MedicationRecomDetail, Long> {

    /**
     * 根据推荐ID获取推荐详情列表
     *
     * @param recommendId
     *
     * @return
     */
    List<MedicationRecomDetail> getDetailsByRecomId(Long recommendId);

    List<MedicationRecomDetail> getDetailsByRecomIdByWrite(Long recommendId);

    Map<Long, List<MedicationRecomDetail>> getRecomDetails(Set<Long> recomIds);

    Map<Long, List<MedicationRecomDetail>> getRecomDetails(List<Long> recomIds);

    List<MedicationRecomDetail> getDetailsByRecomIds(Set<Long> recomIdSet);

    List<MedicationRecomDetail> findByRecommendId(Long recommendId);

    /**
     * 根据处方id 和处方类型获取处方详情
     *
     * @param prescriptionType 处方类型 0-线上 1-线下
     * @param recommendId 处方id
     * @return 处方详情集合
     * @author liuqiuyi
     * @date 2022/6/17 16:33
     */
    List<MedicationRecomDetail> findByRecommendIdAndPrescriptionType(Long recommendId, Integer prescriptionType);
}
