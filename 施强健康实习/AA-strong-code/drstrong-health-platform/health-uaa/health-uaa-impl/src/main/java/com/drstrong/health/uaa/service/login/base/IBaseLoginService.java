package com.drstrong.health.uaa.service.login.base;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.domain.login.Login;

public interface IBaseLoginService {
    Result<Void> process(Login login);
}
