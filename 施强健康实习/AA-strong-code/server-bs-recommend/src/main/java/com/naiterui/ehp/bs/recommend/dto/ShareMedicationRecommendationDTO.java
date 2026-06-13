package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/5/26 14:34
 * @ClassName: ShareMedicationRecommendationDTO
 * @Description : 分享用药建议DTO
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "分享用药建议DTO")
public class ShareMedicationRecommendationDTO {

    @ApiModelProperty("用药建议ID")
    private Long medicationRecommendationId;

    @ApiModelProperty("分享类型，1短信，2微信分享，3二维码")
    private Integer shareType;

    @ApiModelProperty("分享手机号（短信）")
    private String sharePhone;

    @ApiModelProperty("用户中心ID（token）-BD端接口需要传入医生ucId")
    private Long ucUserId;
}
