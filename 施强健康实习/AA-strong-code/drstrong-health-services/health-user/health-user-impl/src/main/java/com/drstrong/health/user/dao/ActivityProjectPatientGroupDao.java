package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.ActivityProjectPatientGroupEntity;
import com.drstrong.health.user.vo.activity.ActivityProjectGroupInfoVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ActivityProjectPatientGroupDao extends BaseMapper<ActivityProjectPatientGroupEntity> {

    int countGroupStructure(@Param("activityGroupName") String activityGroupName, @Param("projectCode") String projectCode, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("ucDoctorIds") List<Long> ucDoctorIds);

    List<ActivityProjectGroupInfoVO> getGroupStructure(@Param("activityGroupName") String activityGroupName, @Param("projectCode") String projectCode, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("ucDoctorIds") List<Long> ucDoctorIds, @Param("offset") int offset, @Param("pageSize") Integer pageSize);

    List<ActivityProjectPatientInfoVO> searchPatientGroup(@Param("activityGroupId") Long activityGroupId, @Param("ucDoctorIds") List<Long> ucDoctorIds, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("offset") int offset, @Param("pageSize") Integer pageSize, @Param("selectBdFlag") Boolean selectBdFlag, @Param("bindUcDoctorIds") List<Long> bindUcDoctorIds, @Param("diagnosisIds") List<Long> diagnosisIds);

    int countPatientGroup(@Param("activityGroupId") Long activityGroupId, @Param("ucDoctorIds") List<Long> ucDoctorIds, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("selectBdFlag") Boolean selectBdFlag, @Param("bindUcDoctorIds") List<Long> bindUcDoctorIds, @Param("diagnosisIds") List<Long> diagnosisIds);

    List<Long> getDistinctDoctorIds(@Param("activityGroupId") Long activityGroupId, @Param("projectCode") String projectCode);

    List<Long> getDistinctPatientIds(@Param("activityGroupId") Long activityGroupId, @Param("projectCode") String projectCode,@Param("ucDoctorIds") List<Long> ucDoctorIds);

    int initBusinessJoinTime();

}
