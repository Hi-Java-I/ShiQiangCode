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
public enum MindBodyParameterTypeEnum {

    ITEM_NORMAL("itemNormal", "商品判断"),
    DIAGNOSES_NORMAL("diagnosesNormal","诊断判断")
    ;

    private final String parameterType;
    private final String parameterDesc;
}
