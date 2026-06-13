package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支付成功后消息 24001
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaySuccessMessage implements ImMessage {

    /**
     * 问诊id
     */
    private String consultId;

    /**
     * 价格,单位分
     */
    private Integer price;

}
