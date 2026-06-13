package com.drstrong.health.satoken.utils;

import cn.dev33.satoken.exception.NotLoginException;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.satoken.at.*;

public class SaAuthUtil {
    private SaAuthUtil() {

    }

    public static void checkLogin() {
        if (StpPatientUtil.isLogin()) {
            StpPatientUtil.checkLogin();
        } else if (StpDoctorUtil.isLogin()) {
            StpDoctorUtil.checkLogin();
        } else if (StpAssistantUtil.isLogin()) {
            StpAssistantUtil.checkLogin();
        } else if (StpDoctorAssistantUtil.isLogin()) {
            StpDoctorAssistantUtil.checkLogin();
        } else if (StpCooperativeHospitalUtil.isLogin()) {
            StpCooperativeHospitalUtil.checkLogin();
        } else if (StpCmsUtil.isLogin()) {
            StpCmsUtil.checkLogin();
        } else if (StpDoctorHelperUtil.isLogin()) {
            StpDoctorHelperUtil.checkLogin();
        } else if (StpTreasurerUtil.isLogin()) {
            StpTreasurerUtil.checkLogin();
        } else {
            throw new NotLoginException(NotLoginException.DEFAULT_MESSAGE, "", "");
        }
    }

    public static String getUcUserId() {
        if (StpPatientUtil.isLogin()) {
            return StpPatientUtil.getLoginId().toString();
        } else if (StpDoctorUtil.isLogin()) {
            return StpDoctorUtil.getLoginId().toString();
        } else if (StpAssistantUtil.isLogin()) {
            return StpAssistantUtil.getLoginId().toString();
        } else if (StpDoctorAssistantUtil.isLogin()) {
            return StpDoctorAssistantUtil.getLoginId().toString();
        } else if (StpCooperativeHospitalUtil.isLogin()) {
            return StpCooperativeHospitalUtil.getLoginId().toString();
        } else if (StpCmsUtil.isLogin()) {
            return StpCmsUtil.getLoginId().toString();
        } else if (StpDoctorHelperUtil.isLogin()) {
            return StpDoctorHelperUtil.getLoginId().toString();
        } else if (StpTreasurerUtil.isLogin()) {
            return StpTreasurerUtil.getLoginId().toString();
        } else {
            throw new NotLoginException(NotLoginException.DEFAULT_MESSAGE, "", "");
        }
    }

    public static Integer getRole() {
        if (StpPatientUtil.isLogin()) {
            return AccountTypeEnum.PATIENT.getValue();
        } else if (StpDoctorUtil.isLogin()) {
            return AccountTypeEnum.DOCTOR.getValue();
        } else if (StpAssistantUtil.isLogin()) {
            return AccountTypeEnum.ASSISTANT.getValue();
        } else if (StpDoctorAssistantUtil.isLogin()) {
            return AccountTypeEnum.DOCTOR_ASSISTANT.getValue();
        } else if (StpCooperativeHospitalUtil.isLogin()) {
            return AccountTypeEnum.COOPERATIVE_HOSPITAL.getValue();
        } else if (StpCmsUtil.isLogin()) {
            return AccountTypeEnum.CMS.getValue();
        } else if (StpDoctorHelperUtil.isLogin()) {
            return AccountTypeEnum.DOCTOR_HELPER.getValue();
        } else if (StpTreasurerUtil.isLogin()) {
            return AccountTypeEnum.TREASURER.getValue();
        } else {
            throw new NotLoginException(NotLoginException.DEFAULT_MESSAGE, "", "");
        }
    }
}
