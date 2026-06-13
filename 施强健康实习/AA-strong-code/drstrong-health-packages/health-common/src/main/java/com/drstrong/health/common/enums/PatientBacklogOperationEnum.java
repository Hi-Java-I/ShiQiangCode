package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author huangpeng
 * @description PatientBacklogOperationEnum
 * @since 2025/8/1
 */
@Getter
@AllArgsConstructor
public enum PatientBacklogOperationEnum {

    CREATE_PRESCRIPTION_UNPAID(11, "生成处方待支付待办"),
    COMPLETE_PRESCRIPTION_UNPAID(12, "完成处方待支付待办"),
    EXPIRE_PRESCRIPTION_UNPAID(13, "失效处方待支付待办"),

    CREATE_XUFANG_REMIND(21, "生成续方提醒待办"),
    COMPLETE_XUFANG_REMIND(22, "完成续方提醒待办"),
    EXPIRE_XUFANG_REMIND(23, "失效续方提醒待办"),

    CREATE_CURE_RESERVE(31, "生成复诊预约待办"),
    COMPLETE_CURE_RESERVE(32, "完成复诊预约待办"),
    EXPIRE_CURE_RESERVE(33, "失效复诊预约待办"),

    CREATE_CURE_REMIND(41, "生成复诊提醒待办"),
    COMPLETE_CURE_REMIND(42, "完成复诊提醒待办"),
    EXPIRE_CURE_REMIND(43, "失效复诊提醒待办"),

    CREATE_SUPPLEMENTARY_MEDICAL_RECORD(51, "生成补充诊疗记录待办"),
    COMPLETE_SUPPLEMENTARY_MEDICAL_RECORD(52, "完成补充诊疗记录待办"),
    EXPIRE_SUPPLEMENTARY_MEDICAL_RECORD(53, "失效补充诊疗记录待办"),

    CREATE_EFFICACY_FOLLOWUP(61, "生成疗效跟踪待办"),
    COMPLETE_EFFICACY_FOLLOWUP(62, "完成疗效跟踪待办"),
    EXPIRE_EFFICACY_FOLLOWUP(63, "失效疗效跟踪待办"),

    CREATE_EFFICACY_FEEDBACK(71, "生成疗效反馈待办"),
    COMPLETE_EFFICACY_FEEDBACK(72, "完成疗效反馈待办"),
    EXPIRE_EFFICACY_FEEDBACK(73, "失效疗效反馈待办"),

    CREATE_SCALE_EVALUATION(81, "生成量表测评待办"),
    COMPLETE_SCALE_EVALUATION(82, "完成量表测评待办"),
    EXPIRE_SCALE_EVALUATION(83, "失效量表测评待办"),

    CREATE_REAL_NAME_AUTHENTICATION(91, "生成实名认证待办"),
    COMPLETE_REAL_NAME_AUTHENTICATION(92, "完成实名认证待办"),
    EXPIRE_REAL_NAME_AUTHENTICATION(93, "失效实名认证待办");

    private Integer value;

    private String name;

    public static PatientBacklogOperationEnum getEnumByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }
}
