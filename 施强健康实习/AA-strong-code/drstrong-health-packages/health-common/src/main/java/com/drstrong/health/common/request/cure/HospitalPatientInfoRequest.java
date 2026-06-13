package com.drstrong.health.common.request.cure;

import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/20 14:52
 */
@Data
public class HospitalPatientInfoRequest extends HospitalBaseRequest {
    /**
     * 卡号类型
     * {@link com.drstrong.health.common.enums.HospitalCardTypeEnum}
     */
    private String cardType;
    /**
     * 号码
     */
    private String cardNumber;
}
