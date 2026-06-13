package com.drstrong.health.common.request.cure;

import lombok.Data;

/**
 * 门诊病历入参
 * @author wuheng
 */
@Data
public class HospitalPatientMedicalRequest extends HospitalBaseRequest {

    /**
     * 卡片类型
     */
    private String cardType;
    /**
     * 身份证号
     */
    private String cardNumber;
    /**
     * 就诊开始日期
     */
    private String consultStartDate;
    /**
     * 就诊结束日期
     */
    private String consultEndDate;
    /**
     * 医院ID
     */
    private Long hospitalId;
    /**
     * 分院ID- 可选
     */
    private String subBranchId;
}
