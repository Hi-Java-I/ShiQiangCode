package com.drstrong.health.common.enums.cure;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *
 * @description ConsultFeeRecordType
 * @author huangpeng
 * @since 2025/11/5
 */
@AllArgsConstructor
@Getter
public enum ConsultFeeRecordTypeEnum {

    START_CONSULT(0, "开启问诊"),
    RENEWAL_CONSULT(1, "续费问诊");

    private final Integer code;
    private final String desc;

}
