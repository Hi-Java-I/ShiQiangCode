package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/5/29 14:05
 * @ClassName: MedicationRecommendationMessage
 * @Description : 用药建议消息体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicationRecommendationMessage implements ImMessage {

    @ApiModelProperty("处方父SN")
    private String prescriptionSn;

    /**
     * 由于前端已写定字段，这里只能用这个
     */
    @ApiModelProperty("医生用户中心ID")
    private Long doctorId;

    @ApiModelProperty("有效期天数")
    private Integer expiredTimeDay;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("文本")
    private String content;
}
