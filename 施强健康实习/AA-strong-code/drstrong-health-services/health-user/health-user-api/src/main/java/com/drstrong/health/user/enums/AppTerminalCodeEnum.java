package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author liuqiuyi
 * @date 2025/9/23 14:59
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum AppTerminalCodeEnum {
    /**
     *
     */
    LBCP("LBCP_PATIENT_PLATFORM", "量表测评"),
    XFGY("XFGY_PATIENT_PLATFORM", "续方购药"),
    ZLJL("ZLJL_PATIENT_PLATFORM", "诊疗记录"),
    ZXYZ("ZXYZ_PATIENT_PLATFORM", "咨询医助"),
    ZYNX("ZYNX_PATIENT_PLATFORM", "职业女性"),
    ZYS("ZYS_PATIENT_PLATFORM", "找医生"),
    WZYS("WZYS_PATIENT_PLATFORM", "咨询医生"),
    ;

    private String code;
    private String name;
}
