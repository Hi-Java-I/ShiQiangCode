package com.drstrong.health.common.request.cure;

import lombok.Data;

/**
 * 门诊病历入参
 * @author wuheng
 */
@Data
public class HospitalMedicalRecordRequest extends HospitalBaseRequest {

    /**
     * 医院患者id
     */
    private String pid;
    /**
     * 就诊开始日期
     */
    private String consultStartDate;
    /**
     * 就诊结束日期
     */
    private String consultEndDate;
}
