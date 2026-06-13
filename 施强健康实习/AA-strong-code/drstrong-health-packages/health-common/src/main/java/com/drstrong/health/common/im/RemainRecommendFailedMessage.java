package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 续方失败 22005
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemainRecommendFailedMessage implements ImMessage {

    /**
     * 医生拒绝续方理由
     */
    private String doctorRejectReason;
}
