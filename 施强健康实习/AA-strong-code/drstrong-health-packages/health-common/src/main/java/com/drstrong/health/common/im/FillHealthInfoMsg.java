package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 填写健康档案消息 29001
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FillHealthInfoMsg implements ImMessage {
    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 值为1时推送病历消息
     */
    private Integer caseMessage;

}
