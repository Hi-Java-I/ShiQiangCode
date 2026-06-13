package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName ActivityProjectOrgBannerVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/8 13:39
 */
@Data
public class ActivityProjectOrgBannerVO {

    @ApiModelProperty("背景链接")
    private String bannerUrl;
    @ApiModelProperty("按钮内容")
    private String button;
}
