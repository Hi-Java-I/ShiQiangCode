package com.drstrong.health.user.service.register;

import com.drstrong.health.common.enums.AccountTypeEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class RegisterInitDataFactory {
    @Resource(name = "doctorRegisterInitDataServiceImpl")
    private IRegisterInitDataService doctorRegisterInitDataService;

    @Resource(name = "patientRegisterInitDataServiceImpl")
    private IRegisterInitDataService patientRegisterInitDataService;

    @Resource(name = "assistantRegisterInitDataServiceImpl")
    private IRegisterInitDataService assistantRegisterInitDataService;

    @Resource(name = "doctorAssistantRegisterInitDataServiceImpl")
    private IRegisterInitDataService doctorAssistantRegisterInitDataService;

    @Resource(name = "cooperativeHospitalRegisterInitDataServiceImpl")
    private IRegisterInitDataService cooperativeHospitalRegisterInitDataServiceImpl;

    @Resource(name = "doctorHelperRegisterInitDataServiceImpl")
    private IRegisterInitDataService doctorHelperRegisterInitDataServiceImpl;

    @Resource(name = "treasurerRegisterInitDataServiceImpl")
    private IRegisterInitDataService treasurerRegisterInitDataServiceImpl;

    public IRegisterInitDataService getServiceByAccountType(Integer accountType) {
        if (AccountTypeEnum.isPatient(accountType)) {
            return patientRegisterInitDataService;
        } else if (AccountTypeEnum.isDoctor(accountType)) {
            return doctorRegisterInitDataService;
        } else if (AccountTypeEnum.isAssistant(accountType)) {
            return assistantRegisterInitDataService;
        } else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
            return doctorAssistantRegisterInitDataService;
        } else if (AccountTypeEnum.isCooperativeHospital(accountType)) {
            return cooperativeHospitalRegisterInitDataServiceImpl;
        } else if (AccountTypeEnum.isDoctorHelper(accountType)){
            return doctorHelperRegisterInitDataServiceImpl;
        } else if (AccountTypeEnum.isTreasurer(accountType)){
            return treasurerRegisterInitDataServiceImpl;
        } else {
            throw new UnsupportedOperationException("不支持该类型账号初始化数据");
        }
    }
}
