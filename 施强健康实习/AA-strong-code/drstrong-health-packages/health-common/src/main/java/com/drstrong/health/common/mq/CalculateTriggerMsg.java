package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CalculateTriggerMsg extends BaseMessage {

    private String businessId;
    private String correlationId;
    private Boolean isNeedToSave;
    private String calculateCode;
    private String calculateType;
    private String calculateTypeCode;
    private String serialNumber;
    private String eventType;
    /**
     * 扩展字段 可以是json也可以是纯文本，业务自己决定
     */
    private String extendInfo;
    

}
