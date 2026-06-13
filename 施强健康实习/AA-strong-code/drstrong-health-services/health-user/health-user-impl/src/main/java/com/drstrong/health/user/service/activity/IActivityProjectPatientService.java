package com.drstrong.health.user.service.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.ClimactericDoctorJoin;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.activityGroup.ActivityProjectDoctorInfoVO;
import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.dto.request.DoctorJoinRequest;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.DoctorJoinProjectInfoDTO;
import com.drstrong.health.user.dto.response.DoctorProjectPatientVO;
import com.drstrong.health.user.dto.response.ObservationDoctorJoinResponse;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityProjectDoctorDetailResponse;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;

import java.util.List;
import java.util.Map;

/**
* @author Administrator
* @description 针对表【activity_project_patient(活动项目患者关联表)】的数据库操作Service
* @createDate 2025-03-06 19:52:22
*/
public interface IActivityProjectPatientService extends IService<ActivityProjectPatientEntity> {

    void handleBindUser(BindUserSourceInfo ucUserSourceInfo);

    Result<Void>  bindActivityUser(ActivityManageInfoRequest activityManageInfoRequest);

    List<ActivityManageInfoResponse> findPatientActivityProjectList(Long userId);

    List<ActivityProjectPatientEntity> getBindList(Integer userType,Long ucUserId);

    ObservationDoctorJoinResponse getObservationDoctorJoin(Long ucDoctorId);

    ClimactericDoctorJoin getClimactericDoctorJoin(Long ucDoctorId);

    Result<Integer> joinProjectDoctorAndPatient(ActivityJoinRequest activityJoinRequest);

    Map<Long, List<ActivityProjectPatientEntity>> getProjectBindUserMap(Integer value, List<Long> projectIds);

    Result<List<ActivityJoinResponse>> joinProjectDoctorAndPatientInfo(ActivityJoinRequest activityJoinRequest);

    PageResult<DoctorProjectPatientVO> searchProjectPatientList(SearchProjectPatientListReq searchProjectPatientListReq);

    void compensatePatientAssociatedProject(Long ucUserId);

    DoctorJoinProjectInfoDTO queryDoctorJoinProjectInfo(DoctorJoinRequest doctorJoinRequest);

    Result<Void> mindBodyBindDoctor(ActivityJoinRequest activityJoinRequest);

    Result<Void> mindBodyBindDoctorLock(ActivityJoinRequest activityJoinRequest);

    List<ActivityJoinResponse> joinProjectDoctorAndPatientInfos(ActivityJoinRequest activityJoinRequest);

    PageResult<ActivityProjectDoctorDetailResponse> getProjectDoctorDetail(ActivityProjectDoctorDetailRequest activityProjectDoctorDetailRequest);

    void updateBacklog(BacklogUpdateRequest backlogUpdateRequest);

    void manuallyRegister(ManuallyRegisterRequest manuallyRegisterRequest);

    void updateAllBacklog(BacklogUpdateRequest backlogUpdateRequest);

    List<ActivityProjectDoctorDetailResponse> getWillRegisterDigitalDoctor();

    List<ActivityJoinResponse> joinedActivityProjects(Long doctorTeamId);

    List<ActivityProjectPatientEntity> getBindProjectList(Integer userType, Long ucUserId);

    ActivityProjectDoctorInfoVO projectDoctorInfos(ActivityProjectPatientDTO request);

    Map<Long, Map<Long, UserJoinProjectInfoVO>> getDoctorPatientProjectLabelInfo(Map<Long, List<Long>> ucIdList);

    List<Long> getProjectIdByUcDoctorId(Long ucDoctorId);
}
