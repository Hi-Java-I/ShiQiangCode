package com.drstrong.health.user.service.register;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.entity.UcUserEntity;

public interface IRegisterInitDataService {
    default Result<Void> initData(UcUserEntity ucUser) {
        throw new UnsupportedOperationException("暂时不支持用户方式初始化数据");
    }
}
