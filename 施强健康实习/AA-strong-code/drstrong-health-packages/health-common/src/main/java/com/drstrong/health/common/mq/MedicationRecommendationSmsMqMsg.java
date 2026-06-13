package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/6/12 18:15
 * @ClassName: MedicationRecommendationSmsMqMsg
 * @Description : 用药建议短信发送MQ
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MedicationRecommendationSmsMqMsg extends BaseMessage {

    @ApiModelProperty("用药建议ID")
    private Long medicationRecommendationId;

    @ApiModelProperty("父处方SN")
    private String parentInstanceSn;

    @ApiModelProperty("分享类型，1短信，2微信分享，3二维码")
    private Integer shareType;

    @ApiModelProperty("分享手机号（短信）")
    private String sharePhone;

    @ApiModelProperty("用户中心ID（token）")
    private Long ucUserId;
}
