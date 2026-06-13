package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 医生签名重试MQ
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PharmacistSignRetryMqMsg extends BaseMessage {

    private Long recomId;
    private String userStr;
    private String signPwd;
    private Integer retryTime;

}
