package com.drstrong.health.im.constants;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;

/**
 * @description: 公有方法
 * @author: xushaohua
 * @date: 2021-8-31
 */
public class CommonSupport {

    public static String getEmUserName(Long ucUserId, Integer role) {
        if (AccountTypeEnum.isDoctor(role)) {
            return "" + ucUserId;
        }
        if (AccountTypeEnum.isPatient(role)) {
            return CommonConstant.PATIENT + ucUserId;
        }
        if (AccountTypeEnum.isDoctorAssistant(role)) {
            return CommonConstant.DOCTOR_ASSISTANT + ucUserId;
        }
        if (AccountTypeEnum.isAssistant(role)) {
            return CommonConstant.ASSISTANT + ucUserId;
        }
        if (AccountTypeEnum.isDoctorHelper(role)) {
            return CommonConstant.DOCTOR_HELPER + ucUserId;
        }
        throw new BusinessException("转化成环信用户名异常");
    }

}
