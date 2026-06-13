package com.naiterui.ehp.bs.cms.modules.active.dto;

import com.alibaba.fastjson.JSON;
import com.alibaba.ocean.rawsdk.client.exception.OceanException;
import com.drstrong.health.common.enums.AccountTypeEnum;

/**
 * @author zws
 */
public class UmengTypeFactory {
    private final UmengType umengType;

    public UmengTypeFactory(Integer platformType, String appKeyParam) {
        if (AccountTypeEnum.isPatient(platformType)) {
            umengType = new UmengMiniType(platformType, appKeyParam);
        } else {
            umengType = new UmengAppType(platformType, appKeyParam);
        }
    }

    public void setParam(boolean isExistDateParam, PlatformDTO platformDTO) {
        umengType.setParam(isExistDateParam, platformDTO);
    }

    public ActiveUserDTO execute() throws OceanException {
        return umengType.execute();
    }
}
