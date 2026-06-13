package com.drstrong.health.uaa.service.login;

;
import com.drstrong.health.common.enums.AccountTypeEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class LoginFactory {
    @Resource(name = "doctorLoginServiceImpl")
    private ILoginService doctorLoginService;

    @Resource(name = "patientLoginServiceImpl")
    private ILoginService patientLoginService;

    @Resource(name = "assistantLoginServiceImpl")
    private ILoginService assistantLoginServiceImpl;

    @Resource(name = "doctorAssistantLoginServiceImpl")
    private ILoginService doctorAssistantLoginService;

    @Resource(name = "cooperativeHospitalLoginServiceImpl")
    private ILoginService cooperativeHospitalLoginServiceImpl;

    @Resource(name = "doctorHelperLoginServiceImpl")
    private ILoginService doctorHelperLoginServiceImpl;

    @Resource(name = "treasurerLoginServiceImpl")
    private ILoginService treasurerLoginServiceImpl;

    public ILoginService getServiceByAccountType(Integer accountType) {
        if (AccountTypeEnum.isPatient(accountType)) {
            return patientLoginService;
        } else if (AccountTypeEnum.isDoctor(accountType)) {
            return doctorLoginService;
        } else if (AccountTypeEnum.isAssistant(accountType)) {
            return assistantLoginServiceImpl;
        } else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
            return doctorAssistantLoginService;
        } else if (AccountTypeEnum.isCooperativeHospital(accountType)) {
            return cooperativeHospitalLoginServiceImpl;
        } else if (AccountTypeEnum.isDoctorHelper(accountType)) {
            return doctorHelperLoginServiceImpl;
        } else if (AccountTypeEnum.isTreasurer(accountType)) {
            return treasurerLoginServiceImpl;
        } else {
            throw new UnsupportedOperationException("不支持该类型账号登录");
        }
    }
}
