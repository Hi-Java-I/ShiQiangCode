package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateRelation;
import com.naiterui.ehp.bs.recommend.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.RecomAndActivityDTO;
import com.naiterui.ehp.bs.recommend.vo.activity.PrescriptionRecomInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface ActivityTemplateRelationMapper extends BaseMapper<ActivityTemplateRelation> {

    List<Long> getUnderwayActivityReleationIds(@Param("id") Long id, @Param("ids") Set<Long> ids);

    List<RecomAndActivityDTO> getActivityRecordListByRecomIdSet(@Param("ids") Set<Long> ids);

    Long getActivityTemplateId(@Param("prescriptionId") Long prescriptionId, @Param("relationType") Integer relationType, @Param("diagnosisIds") List<Long> diagnosisIds);

    ActivityTemplate getById(@Param("activityTemplateId") Long activityTemplateId);

    List<ActivityTemplate> selectList( @Param("ew") QueryWrapper<ActivityTemplate> query);

    List<ActivityTemplateRelation> selectRelationList(@Param("activityTemplateId")Long activityTemplateId);

    List<PrescriptionRecomInfoVO> getPrescriptionRecomByActivityTemplateId(@Param("activityTemplateIdList") List<Long> activityTemplateIdList);

    List<Long> getActivityIdBySerialNumber(@Param("serialNumber") String serialNumber);

    RecomAndActivityDTO getActivityRecordByRecomId(@Param("recomId") Long recomId);

    List<ActivityInfoDTO> listActivityIdBySerialNumber(@Param("serialNumberList") Set<String> serialNumberList);
}
