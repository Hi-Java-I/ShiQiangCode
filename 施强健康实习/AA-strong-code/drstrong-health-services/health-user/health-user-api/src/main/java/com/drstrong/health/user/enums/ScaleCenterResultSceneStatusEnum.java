package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/10/16 10:51
 * @ClassName: ScaleCenterResultSceneStatusEnum
 * @Description : 量表填写完成场景枚举类
 */
@AllArgsConstructor
@Getter
public enum ScaleCenterResultSceneStatusEnum {

    /**
     * 量表填写完成场景枚举类
     */
    DEFAULT(0, "默认", 0, "", ""),

    NOT_APPLY(1, "未申请", 1, "申请购买", ""),

    AFTER_SUBMIT(2, "提交申请后", 0, "", "申请已提交，待医生审核"),

    HANDLE_PRE_MEDICAL_RECORD(3, "医生处理预病历开具处方", 1, "立即购买", "申请已通过，查看治疗方案"),

    PAID(4, "患者已购买", 1, "问诊医生", "已购买，查看治疗方案"),

    CANCEL_PRE_MEDICAL_RECORD(5, "医生取消预病历", 1, "问诊医生", "医生取消申请"),

    TIMEOUT_PRE_MEDICAL_RECORD(6, "医生超时未处理预病历", 1, "问诊医生", "医生超时未处理"),

    INVALID_PRESCRIPTION(7, "医生作废处方/处方失效", 0, "", "申请已通过，查看治疗方案"),

    ;

    /**
     * 场景枚举值
     */
    private final Integer value;

    /**
     * 场景描述
     */
    private final String description;

    /**
     * 按钮是否展示，0-不展示，1-展示
     */
    private final Integer buttonDisplay;

    /**
     * 按钮文案
     */
    private final String buttonText;

    /**
     * 状态文案
     */
    private final String sceneStatusText;

    public static ScaleCenterResultSceneStatusEnum getByValue(Integer value) {
        return Arrays.stream(values())
                .filter(x -> Objects.equals(x.getValue(), value))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
