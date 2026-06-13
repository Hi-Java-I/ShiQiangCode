package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.prescription.PresActivityRelationInfoBO;
import com.naiterui.ehp.bs.recommend.bean.ActivityPresRelation;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 活动处方关联表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
public interface IActivityPresRelationService extends IService<ActivityPresRelation> {

    /**
     * 查询处方活动关系
     *
     * @param presId
     * @param presType  0: 线上  1：线下
     * @return
     */
    ActivityPresRelation getRelationByPresIdAndType(Long presId, int presType);
    /**
     * 处方活动标签
     * @param prescriptionIds
     * @param prescriptionType
     * @return
     */
    Map<Long,Integer> getPresIfExistActivity(List<Long> prescriptionIds, Integer prescriptionType);

    /**
     * 获取处方的活动关联信息【批量】
     *
     * @param serialNumbers
     * @return
     */
    List<PresActivityRelationInfoBO> getActivityRelationBySerialNumbers(List<String> serialNumbers);

    Map<String, Integer> getPresNoteIfExistActivity(List<String> serials);

    /**
     * 校验处方是否临观
     * @param presId
     * @param presType
     * @return
     */
    Boolean checkPreIsActivity(Long presId, int presType);

}
