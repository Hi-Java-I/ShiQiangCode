package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.google.common.collect.Lists;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 审核状态
 * @author admin
 */
public enum AuditStatusEnum {

    SUBMIT(0, "已提交"),
    AUDIT_PASS (1, "审核通过"),
    AUDIT_FAIL (2, "审核不通过"),
    DATA_SUBMIT(3, "资料已提交"),
    DATA_PASS(4, "资料审核通过"),
    DATA_FAIL(5, "资料审核未通过");

    private Integer code;
    private String msg;

    AuditStatusEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据code获取枚举
     * @param code
     * @return
     */
    public static AuditStatusEnum getTitleEnumByCode(int code) {
        AuditStatusEnum[] totalEnums = AuditStatusEnum.class.getEnumConstants();
        for (AuditStatusEnum hospitalLevelEnum : totalEnums) {
            if (hospitalLevelEnum.getCode() == code) {
                return hospitalLevelEnum;
            }
        }
        return null;
    }

    /**
     * 根据code获取枚举
     * @return
     */
    public static List<Integer> getCMSLogAuditStatus() {
        return Lists.newArrayList(AuditStatusEnum.AUDIT_PASS.getCode(),
                AuditStatusEnum.DATA_PASS.getCode(),
                AuditStatusEnum.AUDIT_FAIL.getCode(),
                AuditStatusEnum.DATA_FAIL.getCode());

    }

    public static String getMsgByCode(int code) {
        return Arrays.stream(AuditStatusEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(AuditStatusEnum::getMsg).orElse(CharSequenceUtil.EMPTY);
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
