package com.naiterui.ehp.bs.cms.modules.activityProject.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ActivityProjectOrgManageFacade;
import com.drstrong.health.user.dto.request.activity.ProjectOrgDeleteRequest;
import com.drstrong.health.user.dto.request.activity.QueryAuthOrgInfoRequest;
import com.drstrong.health.user.dto.request.activity.SaveProjectOrgRequest;
import com.drstrong.health.user.dto.response.activity.ProjectOrgInfoResponse;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 项目机构管理
 *
 * @author liuqiuyi
 * @date 2025/5/15 20:51
 */
@RestController
@RequestMapping("/cms/activity")
public class ActivityOrgManageController {
    @Resource
    private ActivityProjectOrgManageFacade activityProjectOrgManageFacade;

    @PostMapping("/org/delete")
    @ApiOperation(value = "删除项目机构", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'act:org:delete')")
    Result<Void> projectOrgDelete(@RequestBody ProjectOrgDeleteRequest projectOrgDeleteRequest) {
        Long userId = UserUtils.getUser().getId();
        projectOrgDeleteRequest.setOperateId(userId);
        return activityProjectOrgManageFacade.projectOrgDelete(projectOrgDeleteRequest);
    }

    @PostMapping("/org/save")
    @ApiOperation(value = "保存项目机构", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'act:org:save')")
    Result<Long> saveProjectOrg(@RequestBody SaveProjectOrgRequest saveProjectOrgRequest) {
        Long userId = UserUtils.getUser().getId();
        saveProjectOrgRequest.setOperatorId(userId);
        return activityProjectOrgManageFacade.saveProjectOrg(saveProjectOrgRequest);
    }

    @PostMapping("/org/queryAuthOrgInfo")
    @ApiOperation(value = "查询有权限的机构id", httpMethod = "POST")
    Result<List<ProjectOrgInfoResponse>> queryAuthOrgInfo(@RequestBody QueryAuthOrgInfoRequest queryAuthOrgInfoRequest) {
        queryAuthOrgInfoRequest.setUserId(UserUtils.getUser().getId());
        return activityProjectOrgManageFacade.queryAuthOrgInfo(queryAuthOrgInfoRequest);
    }
}
