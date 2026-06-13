package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.AppManageFacade;
import com.drstrong.health.user.dto.request.activity.AppManageSaveOrUpdateRequest;
import com.drstrong.health.user.dto.request.activity.AppManageUpdateStatusRequest;
import com.drstrong.health.user.dto.request.activity.AppManageUserConfigRequest;
import com.drstrong.health.user.dto.response.UserAppInformationResponse;
import com.drstrong.health.user.dto.response.UserAppListResponse;
import com.drstrong.health.user.service.app.AppManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/10/21 19:16
 */
@Slf4j
@RestController
@RequestMapping("/app/manage")
public class AppManageController implements AppManageFacade {

    @Resource
    private AppManageService appManageService;

    @Override
    public Result<Void> saveOrUpdate(AppManageSaveOrUpdateRequest appManageSaveOrUpdateRequest) {
        log.info("AppManageFacade saveOrUpdate appManageSaveOrUpdateRequest:{}", appManageSaveOrUpdateRequest);
        appManageService.saveOrUpdate(appManageSaveOrUpdateRequest);
        return Result.success();
    }

    @Override
    public Result<Void> updateStatus(AppManageUpdateStatusRequest appManageUpdateStatusRequest) {
        log.info("AppManageFacade updateStatus appManageUpdateStatusRequest:{}", appManageUpdateStatusRequest);
        appManageService.updateStatus(appManageUpdateStatusRequest);
        return Result.success();
    }

    @Override
    public Result<Void> delete(Long appId) {
        log.info("AppManageFacade delete appId:{}", appId);
        appManageService.delete(appId);
        return Result.success();
    }

    @Override
    public Result<Void> insertUserConfig(AppManageUserConfigRequest appManageUserConfigRequest) {
        log.info("AppManageFacade insertUserConfig appManageUserConfigRequest:{}", appManageUserConfigRequest);
        appManageService.insertUserConfig(appManageUserConfigRequest);
        return Result.success();
    }

    @Override
    public Result<List<UserAppListResponse>> getAppList(@RequestParam("appTerminalCode") String appTerminalCode) {
        return Result.success(appManageService.getAppList(appTerminalCode));
    }

    @Override
    public Result<List<UserAppInformationResponse>> getPatientAppList(@RequestParam("appTerminalCode") String appTerminalCode,
                                                                      @RequestParam(value = "patientUcId", required = false) Long patientUcId) {
        return Result.success(appManageService.getPatientAppList(appTerminalCode, patientUcId));
    }
}
