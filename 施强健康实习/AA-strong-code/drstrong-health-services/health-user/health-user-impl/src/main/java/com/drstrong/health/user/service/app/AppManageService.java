package com.drstrong.health.user.service.app;

import com.drstrong.health.user.dto.request.activity.AppManageSaveOrUpdateRequest;
import com.drstrong.health.user.dto.request.activity.AppManageUpdateStatusRequest;
import com.drstrong.health.user.dto.request.activity.AppManageUserConfigRequest;
import com.drstrong.health.user.dto.response.UserAppInformationResponse;
import com.drstrong.health.user.dto.response.UserAppListResponse;

import java.util.List;

/**
 * @Author andy
 * @CDate 2025/5/6
 */
public interface AppManageService {
    void saveOrUpdate(AppManageSaveOrUpdateRequest appManageSaveOrUpdateRequest);

    void updateStatus(AppManageUpdateStatusRequest appManageUpdateStatusRequest);

    void delete(Long appId);

    void insertUserConfig(AppManageUserConfigRequest appManageUserConfigRequest);

    List<UserAppListResponse> getAppList(String appTerminalCode);

    List<UserAppInformationResponse> getPatientAppList(String appTerminalCode, Long patientUcId);

}