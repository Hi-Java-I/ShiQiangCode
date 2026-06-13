package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/6/19 15:56
 * @ClassName: MedicationRecommendationEsignMqMsg
 * @Description : 用药建议签名签署MQ
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MedicationRecommendationEsignMqMsg extends BaseMessage {

    @ApiModelProperty("用药建议ID")
    private Long medicationRecommendationId;

    @ApiModelProperty("父处方SN")
    private String parentInstanceSn;
}
