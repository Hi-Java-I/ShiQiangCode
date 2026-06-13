package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.UserAppInformationResponse;
import com.drstrong.health.user.dto.response.UserAppListResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/app/manage")
@Api(tags = "App管理API")
public interface AppManageFacade {

    @PostMapping("/saveOrUpdate")
    @ApiOperation(value = "保存应用", notes = "保存应用", httpMethod = "POST")
    Result<Void> saveOrUpdate(@Valid @RequestBody AppManageSaveOrUpdateRequest appManageSaveOrUpdateRequest);

    @PostMapping("/updateStatus")
    @ApiOperation(value = "更改应用状态", notes = "更改应用状态", httpMethod = "POST")
    Result<Void> updateStatus(@Valid @RequestBody AppManageUpdateStatusRequest appManageUpdateStatusRequest);

    @GetMapping("/delete")
    @ApiOperation(value = "删除应用", notes = "删除应用", httpMethod = "GET")
    Result<Void> delete(@RequestParam("appId") Long appId);

    @PostMapping("/insertUserConfig")
    @ApiOperation(value = "添加用户应用权限", notes = "添加用户应用权限", httpMethod = "POST")
    Result<Void> insertUserConfig(@RequestBody AppManageUserConfigRequest appManageUserConfigRequest);

    @GetMapping("/getAppList")
    @ApiOperation(value = "获取用户对应应用信息", notes = "获取用户对应应用信息", httpMethod = "GET")
    Result<List<UserAppListResponse>> getAppList(@RequestParam("appTerminalCode") String appTerminalCode);

    @GetMapping("/getPatientAppList")
    Result<List<UserAppInformationResponse>> getPatientAppList(@RequestParam("appTerminalCode") String appTerminalCode, @RequestParam(value = "patientUcId", required = false) Long patientUcId);


}
