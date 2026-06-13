package com.drstrong.health.user.service.ucenter;

import com.drstrong.health.user.entity.UcUserEntity;

public interface IUcCenterService {
    default UcUserEntity fillUcUserInfo(UcUserEntity ucUserEntity) {
        throw new UnsupportedOperationException("该用户类型暂不支持获取用户信息");
    }

    default void cancel(Long ucUserId) {
        throw new UnsupportedOperationException("该用户类型暂不支持注销");
    }

    default void recovery(Long ucUserId) {
        throw new UnsupportedOperationException("该用户类型暂不支持恢复账号");
    }
}
