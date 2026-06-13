package com.drstrong.health.message.tccc.service.strategy;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.message.tccc.dto.UserDTO;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;

import java.util.List;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/11/9
 */
public abstract class UserStrategy {

    public abstract AccountTypeEnum getAccountTypeEnum();

    public abstract void buildCallerUserInfo(Long userId, CallDetailRecord callDetailRecord);

    public abstract UserDTO buildCalleeUserInfo(Long userId, CallDetailRecord callDetailRecord);

    public abstract List<RegisterSeatRequest> buildRegisterSeatRequest(List<Long> ucUserIds);
}
