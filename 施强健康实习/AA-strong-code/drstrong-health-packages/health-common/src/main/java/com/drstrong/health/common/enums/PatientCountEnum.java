package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: zsy
 * @Date: 2025/2/28 9:51
 */
@AllArgsConstructor
@Getter
public enum PatientCountEnum {

    /**
     * 0-扫码，1-新增绑定患者，2-问诊，3-聊天
     * 西医类型
     */
    SCAN(0, "扫码"),
    BINDING(1, "新增绑定患者"),
    CURE_CONSULT(2, "问诊"),
    IM(3, "聊天"),
    ;

    private final Integer value;
    private final String description;

}