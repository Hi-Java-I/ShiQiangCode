package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.activity.ProjectOrgDeleteRequest;
import com.drstrong.health.user.dto.request.activity.QueryAuthOrgInfoRequest;
import com.drstrong.health.user.dto.request.activity.SaveProjectOrgRequest;
import com.drstrong.health.user.dto.response.activity.ProjectOrgInfoResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * 活动管理 - 机构管理
 *
 * @author liuqiuyi
 * @date 2025/5/15 11:57
 */
@Api(tags = "活动管理 - 机构管理")
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/activity/org")
public interface ActivityProjectOrgManageFacade {

    @PostMapping("/delete")
    @ApiOperation(value = "删除项目机构", httpMethod = "POST")
    Result<Void> projectOrgDelete(@RequestBody @Valid ProjectOrgDeleteRequest projectOrgDeleteRequest);

    @PostMapping("/save")
    @ApiOperation(value = "保存项目机构", httpMethod = "POST")
    Result<Long> saveProjectOrg(@RequestBody @Valid SaveProjectOrgRequest saveProjectOrgRequest);

    @PostMapping("/queryAuthOrgInfo")
    @ApiOperation(value = "查询有权限的机构id", httpMethod = "POST")
    Result<List<ProjectOrgInfoResponse>> queryAuthOrgInfo(@RequestBody @Valid QueryAuthOrgInfoRequest queryAuthOrgInfoRequest);
}
