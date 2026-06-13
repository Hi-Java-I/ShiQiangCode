package com.drstrong.health.third.party.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/11 11:23
 */
@Getter
@AllArgsConstructor
public enum LetaoBusinessCodeEnum {
    /**
     * 待办
     */
    HEALTH_PRIVATE_CHAT("HEALTH_PRIVATE_CHAT", "患者私聊"),
    HEALTH_WAITING_TREATMENT("HEALTH_WAITING_TREATMENT", "问诊待接诊"),
    HEALTH_SIGN_FOR_RECEIPT("HEALTH_SIGN_FOR_RECEIPT", "签收"),
    HEALTH_CONTINUED_PRESCRIPTION("HEALTH_CONTINUED_PRESCRIPTION", "续方"),
    HEALTH_OPEN_AN_APPOINTMENT("HEALTH_OPEN_AN_APPOINTMENT", "录入门诊时间"),
    HEALTH_PRESCRIPTION_TO_BE_PURCHASED("HEALTH_PRESCRIPTION_PURCHASED", "处方待购"),
    HEALTH_UPLOAD_MEDICAL_RECORDS("HEALTH_UPLOAD_MEDICAL_RECORDS", "填写诊断及复诊日期"),

    AGREEMENT_CHECK("AGREEMENT_CHECK", "协定方校验"),
    RECOMMEND_PRESCRIPTION("RECOMMEND_PRESCRIPTION", "推荐处方审核未通过"),

    /**
     * 日程
     */
    HEALTH_SCHEDULE_REVISIT_APPOINTMENT("HEALTH_SCHEDULE_REVISIT_APPOINTMENT", "复诊预约"),

    /**
     * 通知
     */
    HEALTH_DOCTOR_TEAM("doctorTeam", "医生团队"),
    HEALTH_NOT_EFFECT_SCAN("notEffectScan", "未生效扫码"),
    PRESCRIPTION("PRESCRIPTION", "处方"),


    HEALTH_FOLLOWUP_REMINDER("HEALTH_FOLLOWUP_REMINDER","复诊提醒"),
    DOCTOR_REGISTER_REMINDER("DOCTOR_REGISTER_REMINDER","医生注册成功"),
    AGREEMENT_AUDIT("AGREEMENT_AUDIT", "协定方待审核"),
    AGREEMENT_DOCTOR_AUDIT_FAILD("AGREEMENT_DOCTOR_AUDIT_FAILD", "协定方医生审核不通过"),
    HEALTH_FACIAL_RECOGNITION("HEALTH_FACIAL_RECOGNITION","人脸识别"),
    AI_KNOWLEDGE_BASE_QUESTIONNAIRE("AI_KNOWLEDGE_BASE_QUESTIONNAIRE", "AI调查问卷"),
    INTRODUCTION_TO_NEW_FEATURES("INTRODUCTION_TO_NEW_FEATURES", "新功能介绍"),
    PRESCRIPTION_WAIT_PURCHASE_NUM("PRESCRIPTION_WAIT_PURCHASE_NUM", "处方待购数提醒"),
    ;

    private final String value;
    private final String description;

    public static String getDescriptionByValue(String value) {
        return Arrays.stream(LetaoBusinessCodeEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LetaoBusinessCodeEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }
}
