package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.google.common.collect.Lists;
import lombok.Getter;

import java.util.List;

/**
 * @author huangpeng
 * @description BacklogCategoryTypeEnum
 * @since 2025/6/9
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum OtherBacklogCategoryTypeEnum {

    TAX_REGISTER(1, "税务注册", Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_BIND_BANK_CARD.getValue(), BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue(), BacklogBusinessTypeEnum.DOCTOR_FACIAL_RECOGNITION.getValue(), BacklogBusinessTypeEnum.DOCTOR_TAX_UPDATE.getValue())),
    PROTOCOL_PRESCRIPTION(2, "协定方", Lists.newArrayList(BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue())),
    SPECIAL_TOPIC_PROJECT(3, "专题项目", Lists.newArrayList(BacklogBusinessTypeEnum.HEALTH_WAY_THIRD_PARTY_HEALTH_TASK.getValue(), BacklogBusinessTypeEnum.HUI_YI_DAO_THIRD_PARTY_HEALTH_TASK.getValue())),
    TOMORROW_CURE_APPOINTMENT(4, "复诊预约", Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_TOMORROW_CURE.getValue())),
    DOCTOR_TEAM(5, "医生团队", Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_SHARE_CASES.getValue())),
    DOCTOR_COURSE_EXAMS(6, "点播课考试", Lists.newArrayList(BacklogBusinessTypeEnum.LE_TAO_ACADEMY_CALLBACK.getValue(), BacklogBusinessTypeEnum.LE_TAO_ACADEMY_CALLBACK_OVERDUE.getValue())),
    ;

    private int value;
    private String name;

    /**
     * @see com.drstrong.health.common.enums.BacklogBusinessTypeEnum
     */
    private List<Integer> backlogBusinessTypeList;

    OtherBacklogCategoryTypeEnum(int value, String name, List<Integer> backlogBusinessTypeList) {
        this.value = value;
        this.name = name;
        this.backlogBusinessTypeList = backlogBusinessTypeList;
    }

    public static OtherBacklogCategoryTypeEnum getBacklogCategoryTypeEnumByValue(int value) {
        for (OtherBacklogCategoryTypeEnum typeEnum : OtherBacklogCategoryTypeEnum.values()) {
            if (value == typeEnum.getValue()) {
                return typeEnum;
            }
        }
        return null;
    }
}
