package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName FromBannerDefinitionVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/8 14:22
 */
@Data
public class FromBannerDefinitionVO implements Serializable {
    private static final long serialVersionUID = 202504081423523523L;

    @ApiModelProperty("背景链接")
    private String bannerUrl;
    @ApiModelProperty("按钮内容")
    private String button;
    @ApiModelProperty("微信标题")
    private String weChatTitle;
    @ApiModelProperty("微信内容")
    private String weChatMessage;
    @ApiModelProperty("微信图片")
    private String weChatUrl;
    @ApiModelProperty("微信分享链接")
    private String weChatShareUrl;
    @ApiModelProperty("生成项目二维码url")
    private String qrCodeUrl;
    @ApiModelProperty("生成项目欢迎语")
    private String projectWelcomeMessage;
}
