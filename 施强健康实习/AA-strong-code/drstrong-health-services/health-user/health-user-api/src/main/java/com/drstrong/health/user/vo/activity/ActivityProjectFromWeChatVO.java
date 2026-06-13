package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ActivityProjectFromWeChatVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/8 14:21
 */
@Data
public class ActivityProjectFromWeChatVO implements Serializable {
    private static final long serialVersionUID = 202504081422523523L;
    @ApiModelProperty("微信标题")
    private String weChatTitle;
    @ApiModelProperty("微信内容")
    private String weChatMessage;
    @ApiModelProperty("微信图片")
    private String weChatUrl;
    @ApiModelProperty("微信分享链接")
    private String weChatShareUrl;
}
