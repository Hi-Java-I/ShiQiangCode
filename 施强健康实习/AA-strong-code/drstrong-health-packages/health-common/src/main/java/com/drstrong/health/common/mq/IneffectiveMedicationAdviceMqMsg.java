package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/5/23 9:31
 * @ClassName: IneffectiveMedicationAdviceMqMsg
 * @Description : 失效用药建议MQ类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IneffectiveMedicationAdviceMqMsg extends BaseMessage {

    @ApiModelProperty("用药建议ID")
    private Long medicationAdviceId;
}
