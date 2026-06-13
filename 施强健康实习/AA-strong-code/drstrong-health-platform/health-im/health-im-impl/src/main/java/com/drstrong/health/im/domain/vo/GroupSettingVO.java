package com.drstrong.health.im.domain.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 群聊设置VO
 * @author xushaohua
 */
@ApiModel
@Data
public class GroupSettingVO {

    /**
     * 是否置顶
     */
    @ApiModelProperty(value = "是否置顶",required = true)
    private Boolean top = Boolean.FALSE;

    /**
     * 用户姓名，在 iOS Apns 推送时会使用的昵称（仅在推送通知栏内显示的昵称），
     */
    @ApiModelProperty(value = "是否免打扰",required = true)
    private Boolean noDisturbing = Boolean.FALSE;

}
