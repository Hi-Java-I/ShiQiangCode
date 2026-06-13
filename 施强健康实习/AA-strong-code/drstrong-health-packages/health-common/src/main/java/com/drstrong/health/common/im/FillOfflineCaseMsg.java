package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 填写健康档案消息 29007
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FillOfflineCaseMsg implements ImMessage {
    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

}
