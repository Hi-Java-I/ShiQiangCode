package com.naiterui.ehp.bs.cms.modules.activity.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateRelation;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 活动模板关联表
 *
 * @author zzw
 * @date 2022-03-22 10:21:35
 */
@DS(DsName.EHP)
public interface ActivityTemplateRelationMapper extends BaseMapper<ActivityTemplateRelation> {

    /**
     * 获取和未开始活动的关联推荐方/药品冲突的id
     *
     * @param relationIds
     * @param beginTime
     * @param endTime
     * @return
     */
    List<Long> getConflictRelationIds(@Param("id") Long id, @Param("ids") Set<Long> relationIds, @Param("relationType") Integer relationType, @Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /**
     * 进行中的活动关联
     *
     * @param relationIds
     * @return
     */
    List<Long> getUnderwayActivityReleationIds(@Param("id") Long id, @Param("ids") Set<Long> relationIds);


    /**
     * 进行中的活动关联
     * @param id
     * @param relationIds
     * @param beginTime
     * @param endTime
     * @return
     */
    List<Long> getUnderwayActivity(@Param("id") Long id, @Param("ids") Set<Long> relationIds,@Param("relationType") Integer relationType, @Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /**
     * 通过prescriptionId所在活动id
     *
     * @param prescriptionId
     * @return
     */
    Long getActivityTemplateId(@Param("prescriptionId") Long prescriptionId);
}