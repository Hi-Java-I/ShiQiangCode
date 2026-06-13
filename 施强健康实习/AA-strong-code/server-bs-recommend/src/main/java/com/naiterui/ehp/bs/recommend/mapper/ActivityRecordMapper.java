package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityInfoBO;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.domain.group.PatientActGroupRelavantRecomInfoVO;
import com.naiterui.ehp.bs.recommend.dto.ActivityDTO;
import com.naiterui.ehp.bs.recommend.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityVO;
import com.naiterui.ehp.bs.recommend.vo.activity.ClinicalObservationInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@Mapper
public interface ActivityRecordMapper extends BaseMapper<ActivityRecord>{

    IPage<ActivityVO> getActivityListPage(Page<Long> pageParam, @Param("param") ActivityDTO activityDTO);

    IPage<ActivityInfoBO> getActivityInfoPage(Page<Long> pageParam, @Param("param") ActivityInfoDTO activityInfoDTO);

    ClinicalObservationInfoVO getClinicalObservationInfoVOByRecommendId(@Param("recommendId") Long recommendId);

    List<String> getSerialNumberListByActivityId(@Param("activityId") Long activityId,
                                                 @Param("ucDoctorId") Long ucDoctorId,
                                                 @Param("ucPatientIdList") List<Long> ucPatientIdList);

    String getSerialNumberByActivityIdAndPatientIdAndDoctorId(@Param("activityId") Long activityId,
                                                              @Param("doctorId") Long doctorId,
                                                              @Param("patientId") Long patientId);

    // todo 此条sql分数较低，不太好优化，后续从代码层面优化来降低sql的复杂度
    List<PatientActGroupRelavantRecomInfoVO> getSerialNumberListByActivityIdAndPatientIdsAndDoctorId(@Param("activityId") Long activityId,
                                                                                                     @Param("patientIdList") List<Long> patientIdList,
                                                                                                     @Param("doctorId") Long doctorId);

}