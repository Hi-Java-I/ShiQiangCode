package com.drstrong.health.common.constant;

import com.drstrong.health.common.enums.AccountTypeEnum;

/**
 * @Auther: xsh
 * @Date: 2020/8/25
 * @Description: 群组相关常量类
 */
public class GroupMemberContant {
    private GroupMemberContant() {

    }

    /**
     * 成员为患者
     */
    public static final Integer PATIENT = 0;

    /**
     * 成员为医生
     */
    public static final Integer DOCTOR = 1;

    /**
     * 成员为销售
     */
    public static final Integer ASSISTANT = 6;

    /**
     * 成员为医生助手
     */
    public static final Integer DOCTOR_ASSISTANT = 7;

    /**
     * 成员为医生学生账号
     */
    public static final Integer DOCTOR_HELPER = 8;
    public static final Integer TREASURER = 9;

    public static Integer getAccountType(Integer code) {
        if (PATIENT.equals(code)) {
            return AccountTypeEnum.PATIENT.getValue();
        } else if (DOCTOR.equals(code)) {
            return AccountTypeEnum.DOCTOR.getValue();
        } else if (ASSISTANT.equals(code)) {
            return AccountTypeEnum.ASSISTANT.getValue();
        } else if (DOCTOR_ASSISTANT.equals(code)) {
            return AccountTypeEnum.DOCTOR_ASSISTANT.getValue();
        }
        throw new UnsupportedOperationException("不存在该类型账号");
    }

    public static Integer getGroupMemberType(Integer accountType) {
        if (AccountTypeEnum.isPatient(accountType)) {
            return PATIENT;
        } else if (AccountTypeEnum.isDoctor(accountType)) {
            return DOCTOR;
        } else if (AccountTypeEnum.isAssistant(accountType)) {
            return ASSISTANT;
        }
        else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
            return DOCTOR_ASSISTANT;
        }
        throw new UnsupportedOperationException("不存在该类型账号");
    }
}