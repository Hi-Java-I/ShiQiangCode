package com.drstrong.health.user.service.ucenter;

import com.drstrong.health.common.enums.AccountTypeEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class UcCenterFactory {
    @Resource(name = "chCooperativeHospitalServiceImpl")
    private IUcCenterService chCooperativeHospitalServiceImpl;

    @Resource(name = "doctorServiceImpl")
    private IUcCenterService doctorServiceImpl;

    public IUcCenterService getServiceByAccountType(Integer accountType) {
        if (AccountTypeEnum.isCooperativeHospital(accountType)) {
            return chCooperativeHospitalServiceImpl;
        } else if (AccountTypeEnum.isDoctor(accountType)) {
            return doctorServiceImpl;
        } else {
            throw new UnsupportedOperationException("不支持该类型账号获取用户数据");
        }
    }
}
