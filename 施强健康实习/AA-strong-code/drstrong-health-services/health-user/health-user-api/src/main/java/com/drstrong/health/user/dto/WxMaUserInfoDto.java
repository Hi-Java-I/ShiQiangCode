package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Mars
 * @description 小程序端微信用户信息传输类
 * @createDate 2021/9/7 9:49
 */
@Data
@ApiModel("小程序端微信用户信息")
public class WxMaUserInfoDto {

    @ApiModelProperty("用户昵称")
    private String nickName;

    @ApiModelProperty("用户性别 0：未知 1：男 2：女")
    private Integer gender;

    @ApiModelProperty("显示country，province，city所用的语言 en：英文 zh-CN：简体中文 zh_TW：繁体中文")
    private String language;

    @ApiModelProperty("用户所在城市")
    private String city;

    @ApiModelProperty("用户所在省份")
    private String province;

    @ApiModelProperty("用户所在国家")
    private String country;

    @ApiModelProperty("用户头像图片的URL。URL最后一个数值代表正方形头像大小，用户没有头像时该项为空。若用户更换头像，原有头像URL将失效。")
    private String avatarUrl;
}
