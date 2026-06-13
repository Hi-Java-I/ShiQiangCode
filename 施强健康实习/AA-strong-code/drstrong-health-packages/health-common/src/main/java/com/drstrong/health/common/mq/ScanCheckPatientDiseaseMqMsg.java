package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 复诊核销工单：扫码后3h内是否上传诊疗记录校验
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScanCheckPatientDiseaseMqMsg extends BaseMessage {

    /**
     * 扫码时间
     */
    private Date scanTime;

    /**
     * 业务触发人类型
     */
    private Integer businessCreateAccountType;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

}
