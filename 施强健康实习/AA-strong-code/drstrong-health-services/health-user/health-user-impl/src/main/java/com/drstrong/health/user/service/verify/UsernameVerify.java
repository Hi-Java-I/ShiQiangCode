package com.drstrong.health.user.service.verify;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import com.drstrong.health.user.service.ucenter.impl.ChCooperativeHospitalServiceImpl;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class UsernameVerify implements IVerify {
    private String username;

    private Integer accountType;

    @Override
    public IBaseResult exec() {
        if (AccountTypeEnum.isCooperativeHospital(accountType)) {
            ChCooperativeHospitalServiceImpl chCooperativeHospitalServiceImpl = SpringContextHolder.getBean("chCooperativeHospitalServiceImpl", ChCooperativeHospitalServiceImpl.class);
            return null != chCooperativeHospitalServiceImpl.selectByUserName(username) ? ServerErrorCodeEnum.USER_EXIST : ResultStatus.SUCCESS;
        }
        return ResultStatus.SUCCESS;
    }
}
