package com.drstrong.health.cure.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zws
 * 评价状态
 */
@Getter
public enum EvaluationStatusEnum {
    /**
     * 参数值0，数据库值0 待审核
     */
    AWAITING(0, 0, "待审核"),
    /**
     * 参数值1，数据库值1 审核通过
     */
    PASS(1, 1, "审核通过"),
    /**
     * 参数值2，数据库值2 审核不通过
     */
    NO_PASS(2, 2, "审核不通过"),
    /**
     * 参数值3，数据库值1 精选
     */
    SELECT(3, 1, "精选"),
    ;
    /**
     * 参数统一整合的值
     */
    private Integer value;
    /**
     * 数据库中的值
     */
    private Integer code;
    /**
     * 描述
     */
    private String des;

    EvaluationStatusEnum(Integer value, Integer code, String des) {
        this.value = value;
        this.code = code;
        this.des = des;
    }

    public static String getDesBy(Integer index) {
        EvaluationStatusEnum evaluationStatus = Arrays.stream(EvaluationStatusEnum.values()).filter(x -> x.value.equals(index)).findFirst().orElse(null);
        return Optional.ofNullable(evaluationStatus)
                .map(EvaluationStatusEnum::getDes)
                .orElse(null);
    }

    public static boolean isPass(Integer code) {
        return Objects.equals(PASS.getValue(), code);
    }

    /**
     * 判断是否是审核状态
     */
    public static boolean isAuditStatusByValue(Integer value) {
        EvaluationStatusEnum[] auditStatus = {AWAITING, PASS, NO_PASS};
        return Arrays.stream(auditStatus).anyMatch(x -> x.value.equals(value));
    }

    /**
     * 判断是否是精选
     */
    public static boolean isChosenStatusByValue(Integer value) {
        EvaluationStatusEnum[] auditStatus = {SELECT};
        return Arrays.stream(auditStatus).anyMatch(x -> x.value.equals(value));
    }

    /**
     * 转换成审核状态
     */
    public static Integer getAuditStatusCode(Integer index) {
        EvaluationStatusEnum evaluationStatus = Arrays.stream(EvaluationStatusEnum.values())
                .filter(x -> x.value.equals(index) && isAuditStatusByValue(index)).findFirst().orElse(null);
        return Optional.ofNullable(evaluationStatus)
                .map(EvaluationStatusEnum::getCode)
                .orElse(null);
    }

    /**
     * 转换成精选
     */
    public static Integer getChosenStatusCode(Integer index) {
        EvaluationStatusEnum evaluationStatus = Arrays.stream(EvaluationStatusEnum.values())
                .filter(x -> x.value.equals(index) && isChosenStatusByValue(index)).findFirst().orElse(null);
        return Optional.ofNullable(evaluationStatus)
                .map(EvaluationStatusEnum::getCode)
                .orElse(null);
    }

    public static void main(String[] args) {
        System.out.println(EvaluationStatusEnum.getAuditStatusCode(3));
    }
}
