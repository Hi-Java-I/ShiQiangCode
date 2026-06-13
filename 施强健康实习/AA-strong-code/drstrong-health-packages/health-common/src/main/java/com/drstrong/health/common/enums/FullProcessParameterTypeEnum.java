package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全病程事件规则参数配置表
 *
 * @author ：xck
 * @version ：1.0.0
 * @date ：14:04 2025/2/14
 * @description ：全病程事件规则参数配置表
 */
@Getter
@AllArgsConstructor
public enum FullProcessParameterTypeEnum {

    PRESCRIPTION_STATUS("prescriptionStatus", "处方实例状态"),
    CONSULT_STATUS("consultStatus","问诊状态"),
    MEDICATION_STATUS("medicationStatus","处方状态"),
    POSTSALE_STATUS("postSaleStatus","售后状态"),
    ;

    private final String parameterType;
    private final String parameterDesc;
}
