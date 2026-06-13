package com.drstrong.health.cure.enums;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.DesensitizedUtil;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zws
 * 评价人类型
 */
@Getter
public enum EvaluatorTypeEnum {
    /**
     * 系统自动
     */
    SYSTEM(1, "系统"),
    /**
     * 患者评价
     */
    PATIENT(2, "用户"),
    /**
     * 医助评价
     */
    DOCTOR_ASSISTANT(3, "医生助手"),
    ;
    private final Integer code;
    private final String des;
    private static final String NAME_REGEX = "";
    private static final String ID_REGEX = "";

    EvaluatorTypeEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static boolean isSysTem(Integer code) {
        return Objects.equals(SYSTEM.code, code);
    }

    /**
     * 根据评价人姓名获取连接好的评价人类型+姓名
     */
    public String getConnectName(String name) {
        if (Objects.equals(SYSTEM.code, this.code)) {
            return SYSTEM.des;
        } else {
            return this.des + StrPool.DASHED + name;
        }
    }

    /**
     * 根据code和评价人姓名获取连接好的评价人类型+姓名
     */
    public static String getConnectNameByCodeAndName(Integer code, String name) {
        EvaluatorTypeEnum evaluatorTypeEnum = Arrays.stream(EvaluatorTypeEnum.values())
                .filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElse(null);
        return Optional.ofNullable(evaluatorTypeEnum).map(x -> x.getConnectName(name)).orElse(name);
    }

    /**
     * 设置姓名脱敏
     */
    public static String transformNoSensitiveName(String fullName) {
        if (CharSequenceUtil.isNotBlank(fullName)) {
            return DesensitizedUtil.chineseName(fullName);
        }
        return fullName;
    }

    public static String transformNoSensitiveId(String userId) {
        if (CharSequenceUtil.isNotBlank(userId)) {
            return userId.replaceAll("\\w*(\\w{2})", "用户***$1");
        }
        return userId;
    }

}
