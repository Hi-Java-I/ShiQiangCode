package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.product.model.entity.sku.StoreSkuInfoEntity;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectDoctorDetailRequest;
import com.drstrong.health.user.dto.response.DoctorProjectPatientVO;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityProjectDoctorDetailResponse;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【activity_project_patient(活动项目患者/医生关联表)】的数据库操作Mapper
 * @createDate 2025-03-06 19:52:22
 * @Entity com.drstrong.health.user.entity.ActivityProjectPatient
 */
public interface ActivityProjectPatientDao extends BaseMapper<ActivityProjectPatientEntity> {

    List<ActivityManageInfoResponse> findPatientActivityProjectList(@Param("ucUserId") Long userId);

    List<ActivityJoinResponse> getJoinProjectDoctorOrPatient(@Param("request") ActivityJoinRequest request);

    List<ActivityProjectPatientEntity> getProjectBindUserList(@Param("userType") Integer userType,
                                                              @Param("projectIds") List<Long> projectIds);

    Integer getJoinProjectCount(@Param("projectCode") String projectCode, @Param("userType") Integer userType);


    Page<DoctorProjectPatientVO> searchProjectPatientPageList(Page<DoctorProjectPatientVO> page,
                                                          @Param("doctorUcId") Long doctorUcId,
                                                          @Param("projectId") Long projectId,
                                                          @Param("patientName") String patientName);

    List<ActivityJoinResponse> getJoinProjectDoctorOrPatients(@Param("request") ActivityJoinRequest request);

    Page<ActivityProjectDoctorDetailResponse> getProjectDoctorDetailPage(Page<ActivityProjectDoctorDetailResponse> page,
                                                                         @Param("request") ActivityProjectDoctorDetailRequest request);

    List<ActivityProjectDoctorDetailResponse> getProjectDoctorDetailList(@Param("request") ActivityProjectDoctorDetailRequest request);

    List<ActivityJoinResponse> getJoinProjectUser(@Param("request") ActivityJoinRequest activityJoinRequest);

    List<ActivityProjectDoctorDetailResponse> getWillRegisterDigitalDoctor();

    List<ActivityJoinResponse> getUserJoinProjectInfo(@Param("userType") Integer userType, @Param("ucUserIds") List<Long> ucUserIds, @Param("projectCodes") List<String> projectCodes);

}




