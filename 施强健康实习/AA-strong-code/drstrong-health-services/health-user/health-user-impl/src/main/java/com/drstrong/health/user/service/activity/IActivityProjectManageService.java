package com.drstrong.health.user.service.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.activityGroup.ProjectManagerInfoVO;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.entity.ActivityProjectCommonConfigEntity;
import com.drstrong.health.user.entity.ActivityProjectManageEntity;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.drstrong.health.user.vo.activity.DigitalMarketingProjectDetailVO;

import java.util.List;
import java.util.Map;

public interface IActivityProjectManageService extends IService<ActivityProjectManageEntity> {
    ActivityManageInfoResponse getImg(ActivityManageInfoRequest activityManageInfoRequest);

    ActivityManageInfoResponse getProjectStatus(ActivityManageInfoRequest activityManageInfoRequest);

    void activityProjectStatus();

    PageResult<ActivityManageInfoResponse> findPageList(ActivityManageQueryRequest activityManageQueryRequest);

    Result<Void> saveProject(ActivityManageSaveRequest activityManageSaveRequest);

    Result<Void> updateProject(ActivityManageUpdateRequest activityManageUpdateRequest);

    Result<Void> updateProjectContent(ActivityManageUpdateRequest activityManageUpdateRequest);

    ActivityManageInfoResponse getByCode(String projectCode);

    ActivityProjectCommonConfigEntity getCommonConfigByCode(String projectCode);

    ActivityManageInfoResponse queryActivityManageInfoByProjectId(Long projectId);

    Result<Void> updateProjectContentLock(ActivityManageUpdateRequest activityManageUpdateRequest);

    List<ActivityManageInfoResponse> getJoinProjectList(Integer userType, Long ucUserId);

    List<ActivityManageInfoResponse> getProjectList(List<Long> projectIds);

    List<ActivityInfoVO> getActivityInfos(ActivityFindRequest activityFindRequest);

    Result<Void> delete(ActivityManageUpdateRequest activityManageUpdateRequest);

    DigitalMarketingProjectDetailVO getActivityProjectDetailForDigital(Long projectId);

    List<ActivityProjectManageEntity> getByCodeList(List<String> projectCode);

    List<ActivityManageInfoResponse> getActivityList(ActivityManageQueryListRequest request);

    ProjectManagerInfoVO projectManagerInfos(ActivityProjectPatientDTO request);

    Boolean isDoctorManager(String projectCode, Long ucUserId);

    Integer getSourceByCode(String projectCode);

    void buildProjectEventTrace(ActivityEventTraceRequest request);

    Map<Long, String> queryProjectCodeMapByScaleIdList(List<Long> scaleIdList);
}
