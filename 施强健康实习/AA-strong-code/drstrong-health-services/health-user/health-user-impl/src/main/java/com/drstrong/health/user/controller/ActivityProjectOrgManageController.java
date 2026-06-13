package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ActivityProjectOrgManageFacade;
import com.drstrong.health.user.dto.request.activity.ProjectOrgDeleteRequest;
import com.drstrong.health.user.dto.request.activity.QueryAuthOrgInfoRequest;
import com.drstrong.health.user.dto.request.activity.SaveProjectOrgRequest;
import com.drstrong.health.user.dto.response.activity.ProjectOrgInfoResponse;
import com.drstrong.health.user.service.activity.IActivityProjectOrgService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/5/15 13:35
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/activity/org")
public class ActivityProjectOrgManageController implements ActivityProjectOrgManageFacade {
    @Resource
    IActivityProjectOrgService activityProjectOrgService;

    @Override
    public Result<Void> projectOrgDelete(ProjectOrgDeleteRequest projectOrgDeleteRequest) {
        activityProjectOrgService.projectOrgDelete(projectOrgDeleteRequest);
        return Result.success();
    }

    @Override
    public Result<Long> saveProjectOrg(SaveProjectOrgRequest saveProjectOrgRequest) {
        Long orgId = activityProjectOrgService.saveProjectOrg(saveProjectOrgRequest);
        return Result.success(orgId);
    }

    @Override
    public Result<List<ProjectOrgInfoResponse>> queryAuthOrgInfo(QueryAuthOrgInfoRequest queryAuthOrgInfoRequest) {
        List<ProjectOrgInfoResponse> projectOrgInfoResponses = activityProjectOrgService.queryAuthOrgInfo(queryAuthOrgInfoRequest);
        return Result.success(projectOrgInfoResponses);
    }
}
