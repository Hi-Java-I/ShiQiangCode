package com.drstrong.health.user.service.register;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.domain.register.Register;
import com.drstrong.health.user.entity.UcUserEntity;

public interface IRegisterService {
    Result<UcUserEntity> registerByPassword(Register register);

    Result<UcUserEntity> registerByErp(Register register);

    Result<UcUserEntity> silentRegisterByMobile(Register register);

    Result<UcUserEntity> silentRegisterByWechat(Register register);

    Result<UcUserEntity> silentRegisterAliPay(Register toBean);

    boolean workOrderType();
}
