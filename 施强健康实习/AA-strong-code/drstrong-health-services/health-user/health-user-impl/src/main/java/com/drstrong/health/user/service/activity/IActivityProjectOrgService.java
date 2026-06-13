package com.drstrong.health.user.service.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.request.activity.ActivityOrgQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityOrgUpdateRequest;
import com.drstrong.health.user.dto.request.activity.ProjectOrgDeleteRequest;
import com.drstrong.health.user.dto.request.activity.QueryAuthOrgInfoRequest;
import com.drstrong.health.user.dto.request.activity.SaveProjectOrgRequest;
import com.drstrong.health.user.dto.response.activity.ActivityOrgInfoResponse;
import com.drstrong.health.user.dto.response.activity.ProjectOrgInfoResponse;
import com.drstrong.health.user.entity.ActivityProjectOrgEntity;

import java.util.List;
import java.util.Set;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【activity_project_org(活动项目机构信息表)】的数据库操作Service
 * @createDate 2025-03-06 19:45:18
 */
public interface IActivityProjectOrgService extends IService<ActivityProjectOrgEntity> {

    PageResult<ActivityOrgInfoResponse> orgPage(ActivityOrgQueryRequest activityOrgQueryRequest);

    Result<Void> orgUpdate(ActivityOrgUpdateRequest activityOrgUpdateRequest);

    ActivityProjectOrgEntity queryOneOrgByProjectId(Long id);

    ActivityProjectOrgEntity queryOrgById(Long orgId);

    List<ActivityProjectOrgEntity> listOrgByIds(Set<Long> orgIds);

    List<ActivityProjectOrgEntity> listOrgByIdsAndRequest(Set<Long> orgIds, QueryAuthOrgInfoRequest queryAuthOrgInfoRequest);

    List<ActivityProjectOrgEntity> queryOrgByParentId(Long parentOrgId);

    List<ActivityProjectOrgEntity> queryOrgByProjectId(Long projectId);

    List<ActivityProjectOrgEntity> queryOrgByRequest(QueryAuthOrgInfoRequest queryAuthOrgInfoRequest);

    ActivityProjectOrgEntity queryOrgByProjectIdAndName(Long projectId, String orgName);

    /**
     * 项目机构删除
     *
     * @author liuqiuyi
     * @date 2025/5/15 13:38
     */
    void projectOrgDelete(ProjectOrgDeleteRequest projectOrgDeleteRequest);

    /**
     * 项目机构保存
     *
     * @author liuqiuyi
     * @date 2025/5/15 14:24
     */
    Long saveProjectOrg(SaveProjectOrgRequest saveProjectOrgRequest);

    /**
     * 查询有权限的机构id
     *
     * @author liuqiuyi
     * @date 2025/5/15 16:43
     */
    List<ProjectOrgInfoResponse> queryAuthOrgInfo(QueryAuthOrgInfoRequest queryAuthOrgInfoRequest);

    /**
     * 查询当前账号的机构权限
     *
     * @author liuqiuyi
     * @date 2025/5/16 17:16
     */
    Set<Long> checkAndGetUserOrgIds(Long userId, Long queryOrgId);
}
