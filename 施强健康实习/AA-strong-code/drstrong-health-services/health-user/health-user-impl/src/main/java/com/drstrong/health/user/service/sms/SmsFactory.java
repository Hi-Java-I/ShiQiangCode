package com.drstrong.health.user.service.sms;

import com.drstrong.health.common.enums.AccountTypeEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class SmsFactory {
    @Resource(name = "smsPatientServiceImpl")
    private ISmsService smsPatientService;

    @Resource(name = "smsDoctorServiceImpl")
    private ISmsService smsDoctorService;

    @Resource(name = "smsAssistantServiceImpl")
    private ISmsService smsAssistantService;

    public ISmsService getService(Integer accountType) {
        if (AccountTypeEnum.isPatient(accountType)) {
            return smsPatientService;
        } else if (AccountTypeEnum.isDoctor(accountType)) {
            return smsDoctorService;
        } else if (AccountTypeEnum.isAssistant(accountType)){
            return smsAssistantService;
        } else {
            throw new UnsupportedOperationException("不支持该类型账号发送验证码");
        }
    }
}
