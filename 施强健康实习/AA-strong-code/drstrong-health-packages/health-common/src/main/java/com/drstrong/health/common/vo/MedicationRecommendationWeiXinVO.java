package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/6/3 19:52
 * @ClassName: MedicationRecommendationWeiXinVO
 * @Description : 用药建议微信分享VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("用药建议微信分享VO类")
public class MedicationRecommendationWeiXinVO {

    @ApiModelProperty("兼容低版本的网页链接")
    private String defaultMinVersionLink;

    @ApiModelProperty("小程序封面图片")
    private String thumbCoverImage;

    @ApiModelProperty("小程序消息标题")
    private String title;

    @ApiModelProperty("小程序消息描述")
    private String description;

    @ApiModelProperty("小程序页面路径")
    private String path;

    @ApiModelProperty("小程序原始ID")
    private String originalId;

    @ApiModelProperty("是否是正式版，true正式版，false体验版")
    private Boolean officialVersionFlag;

}
