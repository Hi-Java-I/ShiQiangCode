package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.*;

@Getter
public enum UserSceneEnum {


    SCAN_QR_CODE(1, "扫码二维码",
            UcUserSourceEnum.WECHAT_DOCTOR_CODE,
            UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE,
            UcUserSourceEnum.WECHAT_PATIENT_DOCTOR_CODE,
            UcUserSourceEnum.NEWCOMER_INVITATION,
            UcUserSourceEnum.FOLLOWUP_TASK_SMS_LINK_AI,
            UcUserSourceEnum.FOLLOWUP_REMIND_SMS_LINK_AI,
            UcUserSourceEnum.CURE_RESERVE_CONFIRM_SMS_LINK_AI,
            UcUserSourceEnum.SUPPLEMENT_SMS_LINK_AI,
            UcUserSourceEnum.DOCTOR_CONSULT_SMS_LINK),

    SELF_LOGIN(2, "自主登录",
            UcUserSourceEnum.UNKNOWN,
            UcUserSourceEnum.PAYMENT_BY_OTHERS,
            UcUserSourceEnum.SELF_REGISTRATION,
            UcUserSourceEnum.PHONE_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE,
            UcUserSourceEnum.PHONE_CONSULT_RESERVATION_TIME_ADJUST_NOTICE,
            UcUserSourceEnum.VIDEO_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE,
            UcUserSourceEnum.VIDEO_CONSULT_RESERVATION_TIME_ADJUST_NOTICE,
            UcUserSourceEnum.VIDEO_CONSULT_RESERVATION_TIME_PATIENT_NOTICE,
            UcUserSourceEnum.VIDEO_CONSULT_START_NOTICE),

    Cooperative_Hospital(3, "合作医院",
            UcUserSourceEnum.COOPERATIVE_HOSPITAL,
            UcUserSourceEnum.COOPERATIVE_DEPARTMENT,
            UcUserSourceEnum.COOPERATIVE_COMMUNITY,
            UcUserSourceEnum.COOPERATIVE_CUSTOMIZE,
            UcUserSourceEnum.PERSONAL_PUBLIC_ACCOUNT),

    ACTIVITY_PROJECT(4, "活动项目",
            UcUserSourceEnum.ACTIVITY_PROJECT_QR_CODE,
            UcUserSourceEnum.WORKING_WOMEN_SOURCE,
            UcUserSourceEnum.CLIMACTERIC,
            UcUserSourceEnum.WORKING_WOMEN_REACH_SOURCE
            );

    private final Integer value;
    private final String description;
    private final Set<UcUserSourceEnum> sourceCodes;
    private static final Map<Integer, UserSceneEnum> SCENE_MAPPING = new HashMap<>();


    static {
        // 建立来源code到场景的映射
        for (UserSceneEnum scene : values()) {
            for (UcUserSourceEnum source : scene.sourceCodes) {
                SCENE_MAPPING.put(source.getValue(), scene);
            }
        }
    }

    UserSceneEnum(Integer value, String description, UcUserSourceEnum... sources) {
        this.value = value;
        this.description = description;
        this.sourceCodes = new HashSet<>(Arrays.asList(sources));
    }

    public static UserSceneEnum getByValue(Integer value) {
        return Arrays.stream(UserSceneEnum.values())
                .filter(x -> Objects.equals(value, x.getValue()))
                .findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }


    public static Integer fromSource(Integer source) {
        return SCENE_MAPPING.get(source) != null ? SCENE_MAPPING.get(source).getValue() : Cooperative_Hospital.getValue();
    }

}
