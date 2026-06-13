package com.drstrong.health.user.service.activity.bindStrategy;

import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.dto.DoctorOperationResultDTO;
import com.drstrong.health.user.dto.request.activity.ActivityManageUpdateRequest;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;

public interface BindUserStrategy {

    /**
     * 扫码绑定用户来源策略发现
     *
     * @return
     */
    UcUserSourceEnum getStrategyType();

    /**
     * 项目信息策略发现
     *
     * @return
     */
    ActivityEnum getActivityEnum();

    /**
     * 扫码绑定用户来源策略处理
     *
     * @param bindUserSourceInfo
     */
    void handle(BindUserSourceInfo bindUserSourceInfo);

    void doHandleLock(BindUserSourceInfo bindUserSourceInfo);

    /**
     * 项目参与人数策略
     *
     * @param projectCode
     * @return
     */
    Integer joinProjectCount(String projectCode);


    /**
     * cms绑定项目医生
     *
     * @param activityManageUpdateRequest
     */
    DoctorOperationResultDTO cmsBindDoctor(ActivityManageUpdateRequest activityManageUpdateRequest);
}
