package com.drstrong.health.uaa.service.login.base.impl;

import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.service.login.base.IBaseLoginService;
import com.drstrong.health.uaa.service.verify.PhoneVerify;
import com.drstrong.health.uaa.service.verify.SmsCodeVerify;
import com.drstrong.health.uaa.service.verify.VerifyContainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MobileAliPayLoginServiceImpl implements IBaseLoginService {
    public Result<Void> process(Login login) {
        VerifyContainer container = new VerifyContainer();

        // 判断手机是否合法,各种校验策略
        container.addStrategy(new PhoneVerify(login.getMobile()));
        // 不是支付宝的手机核对手机验证码
        if (!login.isAliPayPhone()) {
            container.addStrategy(new SmsCodeVerify(login.getMobile(), login.getSmsCode()));
        }
        IBaseResult result = container.exec();
        return ResultStatus.isFailed(result) ? Result.failed(result) : Result.success(result);
    }
}
