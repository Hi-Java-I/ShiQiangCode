package com.drstrong.health.imapi.domain.dto;


import com.drstrong.health.common.enums.AccountTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 环信用户
 */
@ApiModel
@Data
public class EmUserDTO {
    /**
     * 用户id,环信要求全局唯一
     */
    @ApiModelProperty(value = "用户id",required = true)
    private Long userId;

    /**
     * 用户姓名，在 iOS Apns 推送时会使用的昵称（仅在推送通知栏内显示的昵称），
     */
    // @ApiModelProperty(value = "用户姓名",required = true)
    private String username;

    /**
     * 患者url
     */
    private String headUrl;

    /**
     * 类型
     */
    private AccountTypeEnum accountType;

}
