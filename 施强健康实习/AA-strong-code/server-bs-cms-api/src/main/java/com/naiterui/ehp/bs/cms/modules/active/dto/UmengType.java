package com.naiterui.ehp.bs.cms.modules.active.dto;

import com.alibaba.ocean.rawsdk.ApiExecutor;
import com.alibaba.ocean.rawsdk.client.exception.OceanException;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.naiterui.ehp.bs.cms.modules.active.enums.ApiExecutorEnum;
import lombok.Getter;

/**
 * @author zws
 */
@Getter
public abstract class UmengType {
    private ApiExecutor apiExecutor;

    public UmengType(Integer platformType) {
        if (AccountTypeEnum.isDoctor(platformType)) {
            apiExecutor = new ApiExecutor(ApiExecutorEnum.API_EXECUTOR_1.getAppKey(), ApiExecutorEnum.API_EXECUTOR_1.getSecKey());
        } else {
            apiExecutor = new ApiExecutor(ApiExecutorEnum.API_EXECUTOR_2.getAppKey(), ApiExecutorEnum.API_EXECUTOR_2.getSecKey());
        }
        apiExecutor.setServerHost(ApiExecutorEnum.API_EXECUTOR_1.getServerHost());
    }

    public abstract void setParam(boolean isExistDateParam, PlatformDTO platformDTO);

    public abstract ActiveUserDTO execute() throws OceanException;
}
