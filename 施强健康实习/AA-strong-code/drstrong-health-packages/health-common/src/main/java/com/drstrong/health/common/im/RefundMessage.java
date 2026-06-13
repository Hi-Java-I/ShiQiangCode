package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 退费消息 24002
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundMessage implements ImMessage {
    /**
     * 退费金额，单位分
     */
    private Integer refundFee;

}
